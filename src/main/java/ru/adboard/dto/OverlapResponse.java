
package ru.adboard.dto;

import ru.adboard.entity.OverlapEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OverlapResponse(
        Long id,
        Long slotId,
        Long oldRentalId,
        Long newRentalId,
        BigDecimal coefficient,
        LocalDateTime createdAt
) {
    public static OverlapResponse fromEntity(OverlapEntity overlap) {
        return new OverlapResponse(
                overlap.getId(),
                overlap.getSlot().getId(),
                overlap.getOldRental().getId(),
                overlap.getNewRental().getId(),
                overlap.getCoefficient(),
                overlap.getCreatedAt()
        );
    }
}
