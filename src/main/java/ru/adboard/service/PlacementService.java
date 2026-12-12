
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.dto.PlacementRequest;
import ru.adboard.dto.PlacementResponse;
import ru.adboard.exception.NotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlacementService {

    private final JdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public List<PlacementResponse> findByBoard(Long boardId) {
        return jdbc.query("""
            SELECT p.id, p.board_id, p.user_id, p.ad_id,
                   a.title, a.content, a.target_url,
                   p.start_row, p.start_col, p.width, p.height,
                   p.color, p.status, p.created_at
            FROM ad_placements p
            JOIN ads a ON a.id = p.ad_id
            WHERE p.board_id = ?
            ORDER BY p.created_at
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
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                boardId
        );
    }

    @Transactional
    public PlacementResponse create(Long userId, PlacementRequest request) {
        if (request.width() < 1 || request.height() < 1
                || request.days() < 1) {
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

        if (request.startRow() + request.height() - 1 > board.rows()
                || request.startCol() + request.width() - 1 > board.cols()) {
            throw new IllegalArgumentException(
                    "Прямоугольник выходит за границы доски"
            );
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
                    "Не все ячейки прямоугольника существуют на доске"
            );
        }

        if (cells.stream().anyMatch(cell -> !"FREE".equalsIgnoreCase(cell.status()))) {
            throw new IllegalArgumentException(
                    "Выбранная область содержит занятые ячейки. Используйте перекрытие."
            );
        }

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (SlotInfo cell : cells) {
            BigDecimal cellPrice = jdbc.queryForObject(
                    "SELECT calculate_slot_price(?, ?)",
                    BigDecimal.class,
                    cell.id(),
                    request.days()
            );
            totalPrice = totalPrice.add(cellPrice);
        }

        totalPrice = totalPrice.setScale(2, java.math.RoundingMode.HALF_UP);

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
                    "Недостаточно средств. Необходимо: "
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

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(request.days());

        Long firstRentalId = null;

        for (SlotInfo cell : cells) {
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

            if (firstRentalId == null) {
                firstRentalId = rentalId;
            }
        }

        Long adId = jdbc.queryForObject("""
            INSERT INTO ads
                (rental_id, title, content, target_url)
            VALUES (?, ?, ?, ?)
            RETURNING id
            """,
                Long.class,
                firstRentalId,
                request.title(),
                request.content(),
                request.targetUrl()
        );

        String color = request.color() == null
                ? "#7667E8"
                : request.color();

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

        return new PlacementResponse(
                placementId,
                request.boardId(),
                userId,
                adId,
                request.title(),
                request.content(),
                request.targetUrl(),
                request.startRow(),
                request.startCol(),
                request.width(),
                request.height(),
                color,
                "ACTIVE",
                LocalDateTime.now()
        );
    }


    @Transactional
    public PlacementResponse overlap(
            Long placementId,
            Long newUserId,
            String newTitle,
            String newColor
    ) {
        PlacementResponse old = jdbc.query("""
            SELECT p.id, p.board_id, p.user_id, p.ad_id,
                   a.title, a.content, a.target_url,
                   p.start_row, p.start_col, p.width, p.height,
                   p.color, p.status, p.created_at
            FROM ad_placements p
            JOIN ads a ON a.id = p.ad_id
            WHERE p.id = ?
              AND p.status = 'ACTIVE'
            FOR UPDATE OF p
            """,
                rs -> {
                    if (!rs.next()) {
                        throw new NotFoundException("Активное размещение не найдено");
                    }

                    return new PlacementResponse(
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
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );
                },
                placementId
        );

        if (old.userId().equals(newUserId)) {
            throw new IllegalArgumentException(
                    "Нельзя перекрыть собственное объявление"
            );
        }

        List<Long> slotIds = jdbc.queryForList("""
            SELECT id
            FROM slots
            WHERE board_id = ?
              AND row_num BETWEEN ? AND ?
              AND col_num BETWEEN ? AND ?
            ORDER BY row_num, col_num
            FOR UPDATE
            """,
                Long.class,
                old.boardId(),
                old.startRow(),
                old.startRow() + old.height() - 1,
                old.startCol(),
                old.startCol() + old.width() - 1
        );

        if (slotIds.size() != old.width() * old.height()) {
            throw new IllegalArgumentException(
                    "Не удалось найти все ячейки размещения"
            );
        }

        for (Long slotId : slotIds) {
            Long ownerId = jdbc.query("""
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

            if (ownerId == null) {
                throw new IllegalArgumentException(
                        "Одна из ячеек уже не занята активной арендой"
                );
            }

            if (ownerId.equals(newUserId)) {
                throw new IllegalArgumentException(
                        "Нельзя перекрыть собственную ячейку"
                );
            }
        }

        BigDecimal coefficient = new BigDecimal("1.5");

        for (Long slotId : slotIds) {
            jdbc.update(
                    "CALL perform_overlap(?, ?, ?)",
                    slotId,
                    newUserId,
                    coefficient
            );
        }

        Long firstNewRentalId = jdbc.queryForObject("""
            SELECT id
            FROM rentals
            WHERE slot_id = ?
              AND user_id = ?
              AND status = 'ACTIVE'
            ORDER BY id DESC
            LIMIT 1
            """,
                Long.class,
                slotIds.get(0),
                newUserId
        );

        Long adId = jdbc.queryForObject("""
            INSERT INTO ads (rental_id, title, content, target_url)
            VALUES (?, ?, '', '')
            RETURNING id
            """,
                Long.class,
                firstNewRentalId,
                newTitle
        );

        jdbc.update("""
            UPDATE ad_placements
            SET status = 'OVERLAPPED'
            WHERE id = ?
            """,
                placementId
        );

        String color = newColor == null ? "#E26D8A" : newColor;

        Long newPlacementId = jdbc.queryForObject("""
            INSERT INTO ad_placements
                (board_id, user_id, ad_id,
                 start_row, start_col, width, height, color, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')
            RETURNING id
            """,
                Long.class,
                old.boardId(),
                newUserId,
                adId,
                old.startRow(),
                old.startCol(),
                old.width(),
                old.height(),
                color
        );

        return new PlacementResponse(
                newPlacementId,
                old.boardId(),
                newUserId,
                adId,
                newTitle,
                "",
                "",
                old.startRow(),
                old.startCol(),
                old.width(),
                old.height(),
                color,
                "ACTIVE",
                LocalDateTime.now()
        );
    }


    private record BoardInfo(Long id, int rows, int cols) {
    }

    private record SlotInfo(
            Long id,
            int rowNum,
            int colNum,
            String status
    ) {
    }
}
