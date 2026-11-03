
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.OverlapChainResponse;
import ru.adboard.service.OverlapChainService;

import java.util.List;

@RestController
@RequestMapping("/api/overlap-chains")
@RequiredArgsConstructor
public class OverlapChainController {

    private final OverlapChainService overlapChainService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<OverlapChainResponse> getAll() {
        return overlapChainService.findAll()
                .stream()
                .map(OverlapChainResponse::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public OverlapChainResponse getById(@PathVariable Long id) {
        return OverlapChainResponse.fromEntity(
                overlapChainService.findById(id)
        );
    }

    @GetMapping("/slot/{slotId}")
    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public List<OverlapChainResponse> getBySlot(
            @PathVariable Long slotId
    ) {
        return overlapChainService.findBySlot(slotId)
                .stream()
                .map(OverlapChainResponse::fromEntity)
                .toList();
    }
}
