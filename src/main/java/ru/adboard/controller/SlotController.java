
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.SlotResponse;
import ru.adboard.service.SlotService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @GetMapping("/board/{boardId}")
    @Transactional(readOnly = true)
    public Page<SlotResponse> getByBoard(
            @PathVariable Long boardId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        Page<SlotResponse> result;

        if (status != null && !status.isBlank()) {
            result = slotService.findByBoardAndStatus(
                    boardId,
                    status.toUpperCase(),
                    pageable
            ).map(SlotResponse::fromEntity);
        } else {
            result = slotService.findByBoard(boardId, pageable)
                    .map(SlotResponse::fromEntity);
        }

        return result;
    }

    @GetMapping("/board/{boardId}/available")
    @Transactional(readOnly = true)
    public Page<SlotResponse> getAvailableByBoard(
            @PathVariable Long boardId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return slotService.findByBoardAndStatus(
                boardId,
                "FREE",
                pageable
        ).map(SlotResponse::fromEntity);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public SlotResponse getById(@PathVariable Long id) {
        return SlotResponse.fromEntity(slotService.findById(id));
    }

    @GetMapping("/{id}/price")
    public BigDecimal calculatePrice(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int days
    ) {
        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Количество дней должно быть больше нуля"
            );
        }

        return slotService.calculatePrice(id, days);
    }
}
