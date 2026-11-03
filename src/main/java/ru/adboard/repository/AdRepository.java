
package ru.adboard.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.AdEntity;

import java.util.List;

public interface AdRepository extends JpaRepository<AdEntity, Long> {

    List<AdEntity> findByRentalId(Long rentalId);

    Page<AdEntity> findByRentalId(Long rentalId, Pageable pageable);
}
