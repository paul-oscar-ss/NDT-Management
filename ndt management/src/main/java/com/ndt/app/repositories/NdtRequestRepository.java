package com.ndt.app.repositories;

import com.ndt.app.models.NdtRequest;
import com.ndt.app.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface NdtRequestRepository extends JpaRepository<NdtRequest, Long> {
    List<NdtRequest> findByCreatedBy(User createdBy);
    
    long countByStatus(String status);
    
    @Query("SELECT r.componentName, COUNT(r) FROM NdtRequest r GROUP BY r.componentName")
    List<Object[]> countRequestsByComponent();
    
    @Query("SELECT r.ndtMethod, COUNT(r) FROM NdtRequest r GROUP BY r.ndtMethod")
    List<Object[]> countRequestsByNdtMethod();
}
