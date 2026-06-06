package com.ndt.app.repositories;

import com.ndt.app.models.ComponentDefect;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComponentDefectRepository extends JpaRepository<ComponentDefect, Long> {
}
