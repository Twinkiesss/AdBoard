
package ru.adboard.dto;

import ru.adboard.entity.RentalEntity;

import java.time.LocalDate;

public record RentalResponse(
        Long id,
        Long slotId,
        Long userId,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {
    public static RentalResponse fromEntity(RentalEntity rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getSlot().getId(),
                rental.getUser().getId(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getStatus()
        );
    }
}
