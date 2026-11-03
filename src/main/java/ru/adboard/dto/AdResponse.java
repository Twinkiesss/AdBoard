
package ru.adboard.dto;

import ru.adboard.entity.AdEntity;

public record AdResponse(
        Long id,
        Long rentalId,
        String title,
        String content,
        String imageUrl,
        String targetUrl
) {
    public static AdResponse fromEntity(AdEntity ad) {
        return new AdResponse(
                ad.getId(),
                ad.getRental().getId(),
                ad.getTitle(),
                ad.getContent(),
                ad.getImageUrl(),
                ad.getTargetUrl()
        );
    }
}
