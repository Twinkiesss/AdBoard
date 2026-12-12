
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.SlotEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.SlotRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SlotService {

    private final SlotRepository slotRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<SlotEntity> findByBoard(Long boardId) {
        return slotRepository.findByBoardId(boardId);
    }

    public Page<SlotEntity> findByBoard(
            Long boardId,
            Pageable pageable
    ) {
        return slotRepository.findByBoardId(boardId, pageable);
    }

    public List<SlotEntity> findAvailableByBoard(Long boardId) {
        return slotRepository.findByBoardIdAndStatus(boardId, "FREE");
    }

    public Page<SlotEntity> findByBoardAndStatus(
            Long boardId,
            String status,
            Pageable pageable
    ) {
        return slotRepository.findByBoardIdAndStatus(
                boardId,
                status,
                pageable
        );
    }

    public SlotEntity findById(Long id) {
        return slotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Слот с id " + id + " не найден"
                ));
    }

    public BigDecimal calculatePrice(Long slotId, int days) {
        findById(slotId);

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Количество дней должно быть больше нуля"
            );
        }

        return jdbcTemplate.queryForObject(
                "SELECT calculate_slot_price(?, ?)",
                BigDecimal.class,
                slotId,
                days
        );
    }


    @Transactional
    public SlotEntity save(SlotEntity slot) {
        return slotRepository.save(slot);
    }
}
