
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.TransactionResponse;
import ru.adboard.service.TransactionService;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<TransactionResponse> getByUser(
            @PathVariable Long userId
    ) {
        return transactionService.findByUser(userId)
                .stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }
}
