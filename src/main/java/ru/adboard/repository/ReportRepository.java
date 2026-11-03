package ru.adboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.adboard.entity.ReportEntity;

import java.util.List;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {

    List<ReportEntity> findByStatusOrderByCreatedAtDesc(String status);

    List<ReportEntity> findByReporterId(Long reporterId);
}