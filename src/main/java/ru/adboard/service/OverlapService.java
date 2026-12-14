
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

    private static final BigDecimal INITIAL_COEFFICIENT =
            new BigDecimal("1.5");

    private static final BigDecimal COEFFICIENT_STEP =
            new BigDecimal("0.5");

    private static final BigDecimal MAX_COEFFICIENT =
            new BigDecimal("3.0");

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
        jdbcTemplate.queryForObject(
                "SELECT id FROM slots WHERE id = ? FOR UPDATE",
                Long.class,
                slotId
        );

        BigDecimal coefficient = getNextCoefficient(slotId);

        jdbcTemplate.update(
                "CALL perform_overlap(?, ?, ?)",
                slotId,
                newUserId,
                coefficient
        );
    }

    @Transactional
    public void performOverlap(
            Long slotId,
            Long newUserId,
            BigDecimal ignoredCoefficient
    ) {
        performOverlap(slotId, newUserId);
    }

    private BigDecimal getNextCoefficient(Long slotId) {
        Integer count = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM "overlaps"
            WHERE slot_id = ?
            """,
                Integer.class,
                slotId
        );

        int previousOverlaps = count == null ? 0 : count;

        BigDecimal coefficient = INITIAL_COEFFICIENT.add(
                COEFFICIENT_STEP.multiply(
                        BigDecimal.valueOf(previousOverlaps)
                )
        );

        return coefficient.min(MAX_COEFFICIENT);
    }
}
