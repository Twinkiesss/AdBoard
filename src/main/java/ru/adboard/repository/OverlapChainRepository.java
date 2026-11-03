package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.OverlapChainEntity;

import java.util.List;

public interface OverlapChainRepository extends JpaRepository<OverlapChainEntity, Long> {

    List<OverlapChainEntity> findBySlotIdOrderByDepthAsc(Long slotId);
}