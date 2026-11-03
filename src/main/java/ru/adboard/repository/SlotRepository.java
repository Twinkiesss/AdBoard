
package ru.adboard.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.SlotEntity;

import java.util.List;

public interface SlotRepository extends JpaRepository<SlotEntity, Long> {

    List<SlotEntity> findByBoardId(Long boardId);

    List<SlotEntity> findByBoardIdAndStatus(Long boardId, String status);

    Page<SlotEntity> findByBoardId(Long boardId, Pageable pageable);

    Page<SlotEntity> findByBoardIdAndStatus(
            Long boardId,
            String status,
            Pageable pageable
    );
}
