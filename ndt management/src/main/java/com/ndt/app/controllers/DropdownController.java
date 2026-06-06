package com.ndt.app.controllers;

import com.ndt.app.models.DropdownOption;
import com.ndt.app.services.DropdownService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dropdowns")
public class DropdownController {

    private final DropdownService dropdownService;

    public DropdownController(DropdownService dropdownService) {
        this.dropdownService = dropdownService;
    }

    @GetMapping("/items")
    public List<DropdownOption> getItems(@RequestParam String component) {
        return dropdownService.getItemsByComponent(component);
    }

    @GetMapping("/stages")
    public List<DropdownOption> getStages(@RequestParam String component) {
        return dropdownService.getInspectionStagesByComponent(component);
    }
}
