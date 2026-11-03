
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.RentalResponse;
import ru.adboard.service.RentalService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<RentalResponse> getByUser(
            @PathVariable Long userId
    ) {
        return rentalService.findByUser(userId)
                .stream()
                .map(RentalResponse::fromEntity)
                .toList();
    }

    @GetMapping("/slot/{slotId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<RentalResponse> getBySlot(
            @PathVariable Long slotId
    ) {
        return rentalService.findBySlot(slotId)
                .stream()
                .map(RentalResponse::fromEntity)
                .toList();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<RentalResponse> getByStatus(
            @PathVariable String status
    ) {
        return rentalService.findByStatus(status)
                .stream()
                .map(RentalResponse::fromEntity)
                .toList();
    }

    @PostMapping("/release-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Integer> releaseExpired() {
        int count = rentalService.releaseExpiredRentals();
        return Map.of("releasedCount", count);
    }
}
