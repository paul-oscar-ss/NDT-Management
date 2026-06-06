package com.ndt.app.repositories;

import com.ndt.app.models.Addendum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddendumRepository extends JpaRepository<Addendum, Long> {
    List<Addendum> findByReportIdAndStatus(Long reportId, String status);
}
