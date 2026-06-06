package com.ndt.app.repositories;

import com.ndt.app.models.DropdownOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DropdownOptionRepository extends JpaRepository<DropdownOption, Long> {
    List<DropdownOption> findByCategory(String category);
    List<DropdownOption> findByCategoryAndParentComponent(String category, String parentComponent);
}
