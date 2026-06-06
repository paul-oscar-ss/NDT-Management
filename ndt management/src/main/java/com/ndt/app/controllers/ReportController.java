package com.ndt.app.controllers;

import com.ndt.app.models.Addendum;
import com.ndt.app.models.ComponentDefect;
import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import com.ndt.app.models.User;
import com.ndt.app.repositories.UserRepository;
import com.ndt.app.services.DocumentGenerationService;
import com.ndt.app.services.ReportService;
import com.ndt.app.services.RequestService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;

@Controller
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;
    private final RequestService requestService;
    private final UserRepository userRepository;
    private final DocumentGenerationService documentGenerationService;

    public ReportController(ReportService reportService,
                            RequestService requestService,
                            UserRepository userRepository,
                            DocumentGenerationService documentGenerationService) {
        this.reportService = reportService;
        this.requestService = requestService;
        this.userRepository = userRepository;
        this.documentGenerationService = documentGenerationService;
    }

    @GetMapping("/init/{requestId}")
    public String initReport(@PathVariable Long requestId) {
        NdtRequest request = requestService.getRequestById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));
        
        requestService.updateStatus(requestId, "WAITING_FOR_NDT");
        NdtReport report = reportService.initializeReport(request);
        return "redirect:/report/edit/" + report.getId();
    }

    @GetMapping("/edit/{reportId}")
    public String editReportForm(@PathVariable Long reportId, Model model) {
        NdtReport report = reportService.getReportById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        
        model.addAttribute("report", report);
        return "report-form";
    }

    @PostMapping("/save")
    public String saveReport(@ModelAttribute NdtReport report,
                             @RequestParam(value = "panelId", required = false) String[] panelIds,
                             @RequestParam(value = "numDefects", required = false) Integer[] numDefects,
                             @RequestParam(value = "areaPerPanel", required = false) Double[] areaPerPanels,
                             @RequestParam(value = "defectArea", required = false) Double[] defectAreas) {
        
        // Save core report text
        NdtReport savedReport = reportService.saveOrUpdateReport(report);

        // Update defects list
        reportService.clearDefects(savedReport.getId());
        if (panelIds != null) {
            for (int i = 0; i < panelIds.length; i++) {
                if (panelIds[i] != null && !panelIds[i].trim().isEmpty()) {
                    ComponentDefect defect = new ComponentDefect(
                            savedReport,
                            panelIds[i],
                            numDefects[i] != null ? numDefects[i] : 0,
                            areaPerPanels[i] != null ? areaPerPanels[i] : 0.0,
                            defectAreas[i] != null ? defectAreas[i] : 0.0
                    );
                    reportService.addDefect(savedReport.getId(), defect);
                }
            }
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/submit/{id}")
    public String submitReport(@PathVariable Long id) {
        reportService.updateReportStatus(id, "AWAITING_APPROVAL");
        return "redirect:/dashboard";
    }

    @PostMapping("/approve/{id}")
    public String approveReport(@PathVariable Long id, Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        NdtReport report = reportService.getReportById(id).orElseThrow();
        
        if (user != null) {
            report.setApprovedByName(user.getFullName());
            report.setApprovedByDetails(user.getGrade() + ", " + user.getDivision());
            reportService.saveOrUpdateReport(report);
        }
        
        reportService.updateReportStatus(id, "APPROVED");
        return "redirect:/dashboard";
    }

    @PostMapping("/revert-tester/{id}")
    public String revertToTester(@PathVariable Long id) {
        reportService.triggerTesterCorrectionLoop(id);
        return "redirect:/dashboard";
    }

    @PostMapping("/revert-writer/{id}")
    public String revertToWriter(@PathVariable Long id) {
        reportService.triggerWriterCorrectionLoop(id);
        return "redirect:/dashboard";
    }

    // Addendum Processing
    @PostMapping("/addendum/{id}")
    public String injectAddendum(@PathVariable Long id, 
                                 @RequestParam String addendumContent, 
                                 Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Add pending addendum
        Addendum addendum = reportService.addAddendum(id, addendumContent, user);
        
        // Automatically approve and release immediately, consolidation occurs on compiling
        // For demonstration/workflow, we can auto-approve it, or make it pending.
        // The requirements say: "provide a modular Addendum injection window. This addendum must immediately consolidate into a unified layout for Approver verification and automatically supersede historic variants in all file streams."
        // We will mark it as APPROVED instantly on submit so it consolidates straight away.
        reportService.approveAddendum(addendum.getId());
        
        return "redirect:/dashboard";
    }

    // Apache POI Download Endpoint
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id) throws IOException {
        NdtReport report = reportService.getReportById(id)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));

        byte[] documentBytes = documentGenerationService.generateReportDocx(report);
        
        String cleanReportNo = report.getReportNo().replaceAll("[^a-zA-Z0-9-]", "_");
        String filename = "NDT_Report_" + cleanReportNo + ".docx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return new ResponseEntity<>(documentBytes, headers, HttpStatus.OK);
    }
}
