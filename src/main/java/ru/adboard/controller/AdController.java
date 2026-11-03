
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.AdResponse;
import ru.adboard.service.AdService;

@RestController
@RequestMapping("/api/ads")
@RequiredArgsConstructor
public class AdController {

    private final AdService adService;

    @GetMapping
    @Transactional(readOnly = true)
    public Page<AdResponse> getAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return adService.findAll(pageable)
                .map(AdResponse::fromEntity);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public AdResponse getById(@PathVariable Long id) {
        return AdResponse.fromEntity(adService.findById(id));
    }

    @GetMapping("/rental/{rentalId}")
    @Transactional(readOnly = true)
    public Page<AdResponse> getByRental(
            @PathVariable Long rentalId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return adService.findByRental(rentalId, pageable)
                .map(AdResponse::fromEntity);
    }
}
