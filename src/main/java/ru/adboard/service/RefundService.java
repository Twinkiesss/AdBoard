
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.RefundEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.RefundRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RefundService {

    private final RefundRepository refundRepository;

    public List<RefundEntity> findByUser(Long userId) {
        return refundRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<RefundEntity> findAll() {
        return refundRepository.findAll();
    }

    public RefundEntity findById(Long id) {
        return refundRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Возврат с id " + id + " не найден"
                ));
    }

    @Transactional
    public RefundEntity save(RefundEntity refund) {
        return refundRepository.save(refund);
    }
}
