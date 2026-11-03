
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.entity.ReportEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.ReportRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final ReportRepository reportRepository;

    public List<ReportEntity> findAll() {
        return reportRepository.findAll();
    }

    public List<ReportEntity> findByStatus(String status) {
        return reportRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<ReportEntity> findByReporter(Long reporterId) {
        return reportRepository.findByReporterId(reporterId);
    }

    public ReportEntity findById(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Жалоба с id " + id + " не найдена"
                ));
    }

    @Transactional
    public ReportEntity save(ReportEntity report) {
        return reportRepository.save(report);
    }

    @Transactional
    public void delete(Long id) {
        reportRepository.delete(findById(id));
    }
}
