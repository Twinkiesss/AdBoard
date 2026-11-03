
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.OverlapEntity;
import ru.adboard.repository.OverlapRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OverlapService {

    private final OverlapRepository overlapRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<OverlapEntity> findBySlot(Long slotId) {
        return overlapRepository.findBySlotIdOrderByCreatedAtDesc(slotId);
    }

    public List<OverlapEntity> findAll() {
        return overlapRepository.findAll();
    }

    @Transactional
    public void performOverlap(Long slotId, Long newUserId) {
        jdbcTemplate.update(
                "CALL perform_overlap(?, ?, ?)",
                slotId,
                newUserId,
                new BigDecimal("1.5")
        );
    }

    @Transactional
    public void performOverlap(
            Long slotId,
            Long newUserId,
            BigDecimal coefficient
    ) {
        jdbcTemplate.update(
                "CALL perform_overlap(?, ?, ?)",
                slotId,
                newUserId,
                coefficient
        );
    }
}
