
package ru.adboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.ReportResponse;
import ru.adboard.service.ReportService;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ReportResponse> getAll() {
        return reportService.findAll()
                .stream()
                .map(ReportResponse::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public ReportResponse getById(@PathVariable Long id) {
        return ReportResponse.fromEntity(reportService.findById(id));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ReportResponse> getByStatus(
            @PathVariable String status
    ) {
        return reportService.findByStatus(status)
                .stream()
                .map(ReportResponse::fromEntity)
                .toList();
    }

    @GetMapping("/reporter/{reporterId}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ReportResponse> getByReporter(
            @PathVariable Long reporterId
    ) {
        return reportService.findByReporter(reporterId)
                .stream()
                .map(ReportResponse::fromEntity)
                .toList();
    }
}
