package com.ndt.app.services;

import com.ndt.app.models.DropdownOption;
import com.ndt.app.repositories.DropdownOptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DropdownService {

    private final DropdownOptionRepository dropdownOptionRepository;

    public DropdownService(DropdownOptionRepository dropdownOptionRepository) {
        this.dropdownOptionRepository = dropdownOptionRepository;
    }

    public List<DropdownOption> getComponents() {
        return dropdownOptionRepository.findByCategory("COMPONENT");
    }

    public List<DropdownOption> getItemsByComponent(String component) {
        return dropdownOptionRepository.findByCategoryAndParentComponent("ITEM_NAME", component);
    }

    public List<DropdownOption> getInspectionStagesByComponent(String component) {
        return dropdownOptionRepository.findByCategoryAndParentComponent("INSPECTION_STAGE", component);
    }

    public DropdownOption saveOption(DropdownOption option) {
        return dropdownOptionRepository.save(option);
    }

    public void deleteOption(Long id) {
        dropdownOptionRepository.deleteById(id);
    }

    public List<DropdownOption> getAllOptions() {
        return dropdownOptionRepository.findAll();
    }
}
