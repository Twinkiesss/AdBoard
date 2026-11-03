package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.OverlapEntity;

import java.util.List;

public interface OverlapRepository extends JpaRepository<OverlapEntity, Long> {

    List<OverlapEntity> findBySlotIdOrderByCreatedAtDesc(Long slotId);
}