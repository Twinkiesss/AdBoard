
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.OverlapResponse;
import ru.adboard.entity.UserEntity;
import ru.adboard.repository.UserRepository;
import ru.adboard.service.OverlapService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/overlaps")
@RequiredArgsConstructor
public class OverlapController {

    private final OverlapService overlapService;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<OverlapResponse> getAll() {
        return overlapService.findAll()
                .stream()
                .map(OverlapResponse::fromEntity)
                .toList();
    }

    @GetMapping("/slot/{slotId}")
    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public List<OverlapResponse> getBySlot(
            @PathVariable Long slotId
    ) {
        return overlapService.findBySlot(slotId)
                .stream()
                .map(OverlapResponse::fromEntity)
                .toList();
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Map<String, String> performOverlap(
            @RequestBody PerformOverlapRequest request,
            Authentication authentication
    ) {
        if (request.slotId() == null) {
            throw new IllegalArgumentException(
                    "Необходимо указать slotId"
            );
        }

        UserEntity currentUser = userRepository.findByLogin(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден"
                ));

        if (request.coefficient() == null) {
            overlapService.performOverlap(
                    request.slotId(),
                    currentUser.getId()
            );
        } else {
            if (request.coefficient().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Коэффициент должен быть больше нуля"
                );
            }

            overlapService.performOverlap(
                    request.slotId(),
                    currentUser.getId(),
                    request.coefficient()
            );
        }

        return Map.of(
                "message",
                "Операция перекрытия успешно выполнена"
        );
    }

    public record PerformOverlapRequest(
            Long slotId,
            BigDecimal coefficient
    ) {
    }
}
