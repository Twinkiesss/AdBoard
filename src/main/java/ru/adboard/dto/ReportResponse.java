
package ru.adboard.dto;

import ru.adboard.entity.ReportEntity;

import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        Long reporterId,
        Long adId,
        String reason,
        String status,
        LocalDateTime createdAt
) {
    public static ReportResponse fromEntity(ReportEntity report) {
        return new ReportResponse(
                report.getId(),
                report.getReporter().getId(),
                report.getAd().getId(),
                report.getReason(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}
