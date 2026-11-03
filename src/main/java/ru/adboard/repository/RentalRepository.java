package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.RentalEntity;

import java.util.List;

public interface RentalRepository extends JpaRepository<RentalEntity, Long> {

    List<RentalEntity> findByUserId(Long userId);

    List<RentalEntity> findBySlotIdAndStatus(Long slotId, String status);

    List<RentalEntity> findByStatus(String status);
}