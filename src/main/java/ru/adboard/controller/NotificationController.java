
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.NotificationResponse;
import ru.adboard.service.NotificationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<NotificationResponse> getByUser(
            @PathVariable Long userId
    ) {
        return notificationService.findByUser(userId)
                .stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    @GetMapping("/user/{userId}/unread")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadByUser(
            @PathVariable Long userId
    ) {
        return notificationService.findUnreadByUser(userId)
                .stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("@userAccess.isNotificationOwner(#p0, authentication) or hasRole('ADMIN')")
    public Map<String, String> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);

        return Map.of(
                "message",
                "Уведомление отмечено как прочитанное"
        );
    }
}
