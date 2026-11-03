
package ru.adboard.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import ru.adboard.entity.UserEntity;
import ru.adboard.repository.NotificationRepository;
import ru.adboard.repository.UserRepository;

@Component("userAccess")
@RequiredArgsConstructor
public class UserAccessService {

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public boolean isOwner(Long userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return userRepository.findByLogin(authentication.getName())
                .map(UserEntity::getId)
                .filter(id -> id.equals(userId))
                .isPresent();
    }

    public boolean isNotificationOwner(
            Long notificationId,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Long currentUserId = userRepository.findByLogin(authentication.getName())
                .map(UserEntity::getId)
                .orElse(null);

        if (currentUserId == null) {
            return false;
        }

        return notificationRepository.findById(notificationId)
                .map(notification ->
                        notification.getUser().getId().equals(currentUserId))
                .orElse(false);
    }
}
