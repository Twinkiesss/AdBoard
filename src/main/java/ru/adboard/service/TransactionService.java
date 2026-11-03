
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.adboard.entity.TransactionEntity;
import ru.adboard.repository.TransactionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<TransactionEntity> findByUser(Long userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
