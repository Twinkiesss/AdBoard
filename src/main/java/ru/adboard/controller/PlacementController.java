
package ru.adboard.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.PlacementRequest;
import ru.adboard.dto.PlacementResponse;
import ru.adboard.repository.UserRepository;
import ru.adboard.service.PlacementService;

import java.util.List;

@RestController
@RequestMapping("/api/placements")
@RequiredArgsConstructor
public class PlacementController {

    private final PlacementService placementService;
    private final UserRepository userRepository;

    @GetMapping("/board/{boardId}")
    public List<PlacementResponse> findByBoard(@PathVariable Long boardId) {
        return placementService.findByBoard(boardId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlacementResponse create(
            @Valid @RequestBody PlacementRequest request,
            Authentication authentication
    ) {
        Long userId = userRepository.findByLogin(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден"
                ))
                .getId();

        return placementService.create(userId, request);
    }

    @PostMapping("/{id}/overlap")
    public PlacementResponse overlap(
            @PathVariable Long id,
            @RequestBody OverlapRequest request,
            Authentication authentication
    ) {
        Long userId = userRepository.findByLogin(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден"
                ))
                .getId();

        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException(
                    "Введите название нового объявления"
            );
        }

        return placementService.overlap(
                id,
                userId,
                request.title(),
                request.color()
        );
    }

    public record OverlapRequest(String title, String color) {
    }
}
