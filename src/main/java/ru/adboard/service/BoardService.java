
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.BoardEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.BoardRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    private final BoardRepository boardRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<BoardEntity> findAll() {
        return boardRepository.findAll();
    }

    public Page<BoardEntity> findAll(Pageable pageable) {
        return boardRepository.findAll(pageable);
    }

    public BoardEntity findById(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Доска с id " + id + " не найдена"
                ));
    }

    @Transactional
    public BoardEntity save(BoardEntity board) {
        return boardRepository.save(board);
    }

    @Transactional
    public BigDecimal calculateComplexity(Long boardId) {
        findById(boardId);

        return jdbcTemplate.queryForObject(
                "SELECT calculate_board_complexity(?)",
                BigDecimal.class,
                boardId
        );
    }

    @Transactional
    public void delete(Long id) {
        boardRepository.delete(findById(id));
    }
}
