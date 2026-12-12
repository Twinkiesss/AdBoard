package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.dto.PlacementRequest;
import ru.adboard.dto.PlacementResponse;
import ru.adboard.exception.NotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlacementService {

    private final JdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public List<PlacementResponse> findByBoard(Long boardId) {
        List<PlacementResponse> placements = jdbc.query("""
            SELECT p.id, p.board_id, p.user_id, p.ad_id,
                   a.title, a.content, a.target_url,
                   p.start_row, p.start_col, p.width, p.height,
                   p.color, p.status, p.created_at
            FROM ad_placements p
            JOIN ads a ON a.id = p.ad_id
            WHERE p.board_id = ?
            ORDER BY p.created_at, p.id
            """,
                (rs, rowNum) -> new PlacementResponse(
                        rs.getLong("id"),
                        rs.getLong("board_id"),
                        rs.getLong("user_id"),
                        rs.getLong("ad_id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("target_url"),
                        rs.getInt("start_row"),
                        rs.getInt("start_col"),
                        rs.getInt("width"),
                        rs.getInt("height"),
                        rs.getString("color"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        List.of()
                ),
                boardId
        );

        List<PlacementResponse> result = new ArrayList<>();
        for (PlacementResponse placement : placements) {
            List<PlacementResponse.CellPosition> cells = jdbc.query("""
                SELECT DISTINCT s.row_num, s.col_num
                FROM placement_cells pc
                JOIN slots s ON s.id = pc.slot_id
                JOIN rentals r ON r.slot_id = s.id
                    AND r.user_id = ?
                    AND r.status = 'ACTIVE'
                WHERE pc.placement_id = ?
                ORDER BY s.row_num, s.col_num
                """,
                    (rs, rowNum) -> new PlacementResponse.CellPosition(
                            rs.getInt("row_num"),
                            rs.getInt("col_num")
                    ),
                    placement.userId(),
                    placement.id()
            );

            result.add(new PlacementResponse(
                    placement.id(),
                    placement.boardId(),
                    placement.userId(),
                    placement.adId(),
                    placement.title(),
                    placement.content(),
                    placement.targetUrl(),
                    placement.startRow(),
                    placement.startCol(),
                    placement.width(),
                    placement.height(),
                    placement.color(),
                    placement.status(),
                    placement.createdAt(),
                    cells
            ));
        }
        return result;
    }

    /**
     * Creates a rectangular placement. Free cells are rented normally;
     * occupied cells are taken over through the existing perform_overlap
     * database procedure. The old placement keeps all cells not selected
     * for the new placement.
     */
    @Transactional
    public PlacementResponse create(Long userId, PlacementRequest request) {
        if (request.width() < 1 || request.height() < 1 || request.days() < 1) {
            throw new IllegalArgumentException("Некорректные размеры или срок аренды");
        }

        BoardInfo board = jdbc.query("""
            SELECT id, rows, cols
            FROM boards
            WHERE id = ?
            FOR UPDATE
            """,
                rs -> {
                    if (!rs.next()) {
                        throw new NotFoundException("Доска не найдена");
                    }
                    return new BoardInfo(
                            rs.getLong("id"),
                            rs.getInt("rows"),
                            rs.getInt("cols")
                    );
                },
                request.boardId()
        );

        if (request.startRow() < 1 || request.startCol() < 1
                || request.startRow() + request.height() - 1 > board.rows()
                || request.startCol() + request.width() - 1 > board.cols()) {
            throw new IllegalArgumentException("Область выходит за границы доски");
        }

        List<SlotInfo> cells = jdbc.query("""
            SELECT id, row_num, col_num, status
            FROM slots
            WHERE board_id = ?
              AND row_num BETWEEN ? AND ?
              AND col_num BETWEEN ? AND ?
            ORDER BY row_num, col_num
            FOR UPDATE
            """,
                (rs, rowNum) -> new SlotInfo(
                        rs.getLong("id"),
                        rs.getInt("row_num"),
                        rs.getInt("col_num"),
                        rs.getString("status")
                ),
                request.boardId(),
                request.startRow(),
                request.startRow() + request.height() - 1,
                request.startCol(),
                request.startCol() + request.width() - 1
        );

        int expectedCells = request.width() * request.height();
        if (cells.size() != expectedCells) {
            throw new IllegalArgumentException(
                    "Не все ячейки выбранной области существуют на доске"
            );
        }

        List<SlotInfo> freeCells = new ArrayList<>();
        List<OccupiedCell> occupiedCells = new ArrayList<>();

        for (SlotInfo cell : cells) {
            Long ownerId = findActiveOwner(cell.id());
            if (ownerId == null) {
                freeCells.add(cell);
            } else {
                if (ownerId.equals(userId)) {
                    throw new IllegalArgumentException(
                            "Нельзя перекрыть собственное объявление (ячейка "
                                    + cell.rowNum() + ":" + cell.colNum() + ")"
                    );
                }
                occupiedCells.add(new OccupiedCell(cell, ownerId));
            }
        }

        // Calculate and charge only for the cells that were free before this placement.
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (SlotInfo cell : freeCells) {
            BigDecimal cellPrice = jdbc.queryForObject(
                    "SELECT calculate_slot_price(?, ?)",
                    BigDecimal.class,
                    cell.id(),
                    request.days()
            );
            totalPrice = totalPrice.add(cellPrice);
        }
        totalPrice = totalPrice.setScale(2, RoundingMode.HALF_UP);

        if (totalPrice.signum() > 0) {
            BigDecimal balance = jdbc.query("""
                SELECT balance
                FROM users
                WHERE id = ?
                FOR UPDATE
                """,
                    rs -> {
                        if (!rs.next()) {
                            throw new NotFoundException("Пользователь не найден");
                        }
                        return rs.getBigDecimal("balance");
                    },
                    userId
            );

            if (balance.compareTo(totalPrice) < 0) {
                throw new IllegalArgumentException(
                        "Недостаточно средств за свободные ячейки. Необходимо: "
                                + totalPrice + ", доступно: " + balance
                );
            }

            jdbc.update("""
                INSERT INTO transactions
                    (user_id, type, amount, balance_after, created_at)
                VALUES (?, 'PURCHASE', ?, ?, NOW())
                """,
                    userId,
                    totalPrice.negate(),
                    balance.subtract(totalPrice)
            );
        }

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(request.days());
        List<Long> newRentalIds = new ArrayList<>();

        // Remove stale links left by expired rentals before reusing a free cell.
        for (SlotInfo cell : freeCells) {
            jdbc.update("DELETE FROM placement_cells WHERE slot_id = ?", cell.id());
        }

        // Free cells are rented without invoking the overlap procedure.
        for (SlotInfo cell : freeCells) {
            Long rentalId = jdbc.queryForObject("""
                INSERT INTO rentals
                    (slot_id, user_id, start_date, end_date, status)
                VALUES (?, ?, ?, ?, 'ACTIVE')
                RETURNING id
                """,
                    Long.class,
                    cell.id(),
                    userId,
                    start,
                    end
            );
            newRentalIds.add(rentalId);
        }

        // Occupied cells use the existing database procedure, preserving
        // its compensation/refund/notification rules.
        BigDecimal coefficient = new BigDecimal("1.5");
        for (OccupiedCell occupied : occupiedCells) {
            Long slotId = occupied.slot().id();

            jdbc.update("CALL perform_overlap(?, ?, ?)", slotId, userId, coefficient);

            Long newRentalId = jdbc.query("""
                SELECT id
                FROM rentals
                WHERE slot_id = ?
                  AND user_id = ?
                  AND status = 'ACTIVE'
                ORDER BY id DESC
                LIMIT 1
                """,
                    rs -> rs.next() ? rs.getLong("id") : null,
                    slotId,
                    userId
            );

            if (newRentalId == null) {
                throw new IllegalStateException(
                        "Процедура перекрытия не создала новую аренду для ячейки "
                                + occupied.slot().rowNum() + ":"
                                + occupied.slot().colNum()
                );
            }

            jdbc.update(
                    "UPDATE rentals SET start_date = ?, end_date = ? WHERE id = ?",
                    start,
                    end,
                    newRentalId
            );
            newRentalIds.add(newRentalId);

            // The old placement loses only this cell; its other cells remain linked.
            jdbc.update("DELETE FROM placement_cells WHERE slot_id = ?", slotId);
        }

        if (newRentalIds.isEmpty()) {
            throw new IllegalStateException("Не удалось создать аренду ни для одной ячейки");
        }

        Long firstRentalId = newRentalIds.get(0);
        String content = request.content() == null ? "" : request.content();
        String targetUrl = request.targetUrl() == null ? "" : request.targetUrl();

        Long adId = jdbc.queryForObject("""
            INSERT INTO ads (rental_id, title, content, target_url)
            VALUES (?, ?, ?, ?)
            RETURNING id
            """,
                Long.class,
                firstRentalId,
                request.title(),
                content,
                targetUrl
        );

        String color = request.color() == null ? "#7667E8" : request.color();

        Long placementId = jdbc.queryForObject("""
            INSERT INTO ad_placements
                (board_id, user_id, ad_id,
                 start_row, start_col, width, height, color, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')
            RETURNING id
            """,
                Long.class,
                request.boardId(),
                userId,
                adId,
                request.startRow(),
                request.startCol(),
                request.width(),
                request.height(),
                color
        );

        // A placement may own any set of cells. It is not limited to a rectangle
        // after subsequent partial overlaps.
        for (SlotInfo cell : cells) {
            jdbc.update("""
                INSERT INTO placement_cells (placement_id, slot_id)
                VALUES (?, ?)
                """,
                    placementId,
                    cell.id()
            );
        }

        // Retire only old placements that have no cells left.
        jdbc.update("""
            UPDATE ad_placements p
            SET status = 'OVERLAPPED'
            WHERE p.board_id = ?
              AND p.status = 'ACTIVE'
              AND NOT EXISTS (
                  SELECT 1
                  FROM placement_cells pc
                  WHERE pc.placement_id = p.id
              )
            """,
                request.boardId()
        );

        List<PlacementResponse.CellPosition> positions = cells.stream()
                .map(cell -> new PlacementResponse.CellPosition(
                        cell.rowNum(),
                        cell.colNum()
                ))
                .toList();

        return new PlacementResponse(
                placementId,
                request.boardId(),
                userId,
                adId,
                request.title(),
                content,
                targetUrl,
                request.startRow(),
                request.startCol(),
                request.width(),
                request.height(),
                color,
                "ACTIVE",
                LocalDateTime.now(),
                positions
        );
    }

    private Long findActiveOwner(Long slotId) {
        return jdbc.query("""
            SELECT user_id
            FROM rentals
            WHERE slot_id = ?
              AND status = 'ACTIVE'
            ORDER BY id DESC
            LIMIT 1
            """,
                rs -> rs.next() ? rs.getLong("user_id") : null,
                slotId
        );
    }

    private record BoardInfo(Long id, int rows, int cols) {
    }

    private record SlotInfo(Long id, int rowNum, int colNum, String status) {
    }

    private record OccupiedCell(SlotInfo slot, Long ownerId) {
    }
}
