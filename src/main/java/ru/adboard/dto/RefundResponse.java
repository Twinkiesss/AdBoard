
package ru.adboard.dto;

import ru.adboard.entity.RefundEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(
        Long id,
        Long overlapId,
        Long userId,
        BigDecimal amount,
        LocalDateTime createdAt
) {
    public static RefundResponse fromEntity(RefundEntity refund) {
        return new RefundResponse(
                refund.getId(),
                refund.getOverlap().getId(),
                refund.getUser().getId(),
                refund.getAmount(),
                refund.getCreatedAt()
        );
    }
}
