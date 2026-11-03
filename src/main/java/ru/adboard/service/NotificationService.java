
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.NotificationEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.NotificationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<NotificationEntity> findByUser(Long userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<NotificationEntity> findUnreadByUser(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalse(userId);
    }

    public List<NotificationEntity> findAll() {
        return notificationRepository.findAll();
    }

    @Transactional
    public NotificationEntity save(NotificationEntity notification) {
        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAsRead(Long id) {
        NotificationEntity notification = notificationRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Уведомление с id " + id + " не найдено"
                ));

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
}
