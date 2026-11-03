
package ru.adboard.dto;

import ru.adboard.entity.SlotEntity;

import java.math.BigDecimal;

public record SlotResponse(
        Long id,
        Long boardId,
        Integer rowNum,
        Integer colNum,
        BigDecimal basePrice,
        BigDecimal positionWeight,
        String status
) {
    public static SlotResponse fromEntity(SlotEntity slot) {
        return new SlotResponse(
                slot.getId(),
                slot.getBoard().getId(),
                slot.getRowNum(),
                slot.getColNum(),
                slot.getBasePrice(),
                slot.getPositionWeight(),
                slot.getStatus()
        );
    }
}
