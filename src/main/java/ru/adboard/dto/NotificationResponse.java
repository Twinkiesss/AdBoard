
package ru.adboard.dto;

import ru.adboard.entity.NotificationEntity;

import java.time.LocalDateTime;
import java.util.Map;

public record NotificationResponse(
        Long id,
        Long userId,
        String type,
        Map<String, Object> payload,
        Boolean isRead,
        LocalDateTime createdAt
) {
    public static NotificationResponse fromEntity(NotificationEntity notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUser().getId(),
                notification.getType(),
                notification.getPayload(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
