
package ru.adboard.dto;

import ru.adboard.entity.OverlapChainEntity;

import java.time.LocalDateTime;

public record OverlapChainResponse(
        Long id,
        Long slotId,
        Integer depth,
        Long rootOverlapId,
        LocalDateTime createdAt
) {
    public static OverlapChainResponse fromEntity(OverlapChainEntity chain) {
        return new OverlapChainResponse(
                chain.getId(),
                chain.getSlot().getId(),
                chain.getDepth(),
                chain.getRootOverlap() != null
                        ? chain.getRootOverlap().getId()
                        : null,
                chain.getCreatedAt()
        );
    }
}
