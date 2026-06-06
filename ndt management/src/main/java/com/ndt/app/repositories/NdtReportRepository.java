package com.ndt.app.repositories;

import com.ndt.app.models.NdtReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NdtReportRepository extends JpaRepository<NdtReport, Long> {
    Optional<NdtReport> findByReportNo(String reportNo);
    long countByStatus(String status);
}
