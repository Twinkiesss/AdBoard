package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.RefundEntity;

import java.util.List;

public interface RefundRepository extends JpaRepository<RefundEntity, Long> {

    List<RefundEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}