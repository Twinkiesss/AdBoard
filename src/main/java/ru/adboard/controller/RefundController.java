
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.RefundResponse;
import ru.adboard.service.RefundService;

import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<RefundResponse> getAll() {
        return refundService.findAll()
                .stream()
                .map(RefundResponse::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public RefundResponse getById(@PathVariable Long id) {
        return RefundResponse.fromEntity(refundService.findById(id));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<RefundResponse> getByUser(@PathVariable Long userId) {
        return refundService.findByUser(userId)
                .stream()
                .map(RefundResponse::fromEntity)
                .toList();
    }
}
