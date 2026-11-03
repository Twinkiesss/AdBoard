
package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.BoardEntity;

public interface BoardRepository extends JpaRepository<BoardEntity, Long> {
}
