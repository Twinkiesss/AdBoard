
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.adboard.entity.BoardEntity;
import ru.adboard.service.BoardService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @GetMapping
    public Page<BoardEntity> getAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return boardService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public BoardEntity getById(@PathVariable Long id) {
        return boardService.findById(id);
    }

    @PostMapping
    public BoardEntity create(@RequestBody BoardEntity board) {
        return boardService.save(board);
    }

    @PostMapping("/{id}/calculate-complexity")
    public BigDecimal calculateComplexity(@PathVariable Long id) {
        return boardService.calculateComplexity(id);
    }
}
