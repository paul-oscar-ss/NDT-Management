package com.ndt.app.controllers;

import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import com.ndt.app.models.User;
import com.ndt.app.repositories.NdtRequestRepository;
import com.ndt.app.repositories.UserRepository;
import com.ndt.app.services.ReportService;
import com.ndt.app.services.RequestService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final RequestService requestService;
    private final ReportService reportService;
    private final NdtRequestRepository requestRepository;

    public DashboardController(UserRepository userRepository,
                               RequestService requestService,
                               ReportService reportService,
                               NdtRequestRepository requestRepository) {
        this.userRepository = userRepository;
        this.requestService = requestService;
        this.reportService = reportService;
        this.requestRepository = requestRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal, Authentication authentication) {
        if (principal == null) {
            return "redirect:/login";
        }

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + principal.getName()));

        model.addAttribute("currentUser", user);

        // Determine primary role
        String primaryRole = "ROLE_REQUESTER";
        if (authentication.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_ADMIN"))) {
            primaryRole = "ROLE_ADMIN";
        } else if (authentication.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_APPROVER"))) {
            primaryRole = "ROLE_APPROVER";
        } else if (authentication.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_FACILITY"))) {
            primaryRole = "ROLE_FACILITY";
        } else if (authentication.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_WRITER"))) {
            primaryRole = "ROLE_WRITER";
        } else if (authentication.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ROLE_TESTER"))) {
            primaryRole = "ROLE_TESTER";
        }
        model.addAttribute("role", primaryRole);

        // Load listings
        List<NdtRequest> allRequests = requestService.getAllRequests();
        List<NdtReport> allReports = reportService.getAllReports();
        
        if ("ROLE_REQUESTER".equals(primaryRole)) {
            model.addAttribute("requests", requestService.getRequestsByUser(user));
        } else {
            model.addAttribute("requests", allRequests);
        }
        model.addAttribute("reports", allReports);

        // Compute Chart Metrics
        // 1. Request Status Counts
        Map<String, Long> requestStats = new HashMap<>();
        requestStats.put("Saved", allRequests.stream().filter(r -> "SAVED".equalsIgnoreCase(r.getStatus())).count());
        requestStats.put("Awaiting Approval", allRequests.stream().filter(r -> "SUBMITTED".equalsIgnoreCase(r.getStatus()) || "AWAITING_APPROVAL".equalsIgnoreCase(r.getStatus())).count());
        requestStats.put("Yet to be received", allRequests.stream().filter(r -> "YET_TO_RECEIVE".equalsIgnoreCase(r.getStatus())).count());
        requestStats.put("Awaiting NDT", allRequests.stream().filter(r -> "AWAITING_NDT".equalsIgnoreCase(r.getStatus())).count());
        requestStats.put("Waiting for NDT", allRequests.stream().filter(r -> "WAITING_FOR_NDT".equalsIgnoreCase(r.getStatus())).count());
        requestStats.put("Closed", allRequests.stream().filter(r -> "CLOSED".equalsIgnoreCase(r.getStatus())).count());
        model.addAttribute("requestStats", requestStats);

        // 2. Report Status Counts
        Map<String, Long> reportStats = new HashMap<>();
        reportStats.put("Report pending", allReports.stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count());
        reportStats.put("Report in progress", allReports.stream().filter(r -> "IN_PROGRESS".equalsIgnoreCase(r.getStatus())).count());
        reportStats.put("Awaiting verification", allReports.stream().filter(r -> "AWAITING_VERIFICATION".equalsIgnoreCase(r.getStatus())).count());
        reportStats.put("Awaiting review", allReports.stream().filter(r -> "AWAITING_REVIEW".equalsIgnoreCase(r.getStatus())).count());
        reportStats.put("Awaiting Approval", allReports.stream().filter(r -> "AWAITING_APPROVAL".equalsIgnoreCase(r.getStatus())).count());
        reportStats.put("Report approved", allReports.stream().filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus())).count());
        model.addAttribute("reportStats", reportStats);

        // 3. Dynamic Request Segmented by NDT Method (For Facility Head)
        Map<String, Long> ndtMethodStats = new HashMap<>();
        for (Object[] row : requestRepository.countRequestsByNdtMethod()) {
            String method = row[0] != null ? row[0].toString() : "Unknown";
            Long count = (Long) row[1];
            ndtMethodStats.put(method, count);
        }
        model.addAttribute("ndtMethodStats", ndtMethodStats);

        // 4. Component segmentations
        Map<String, Long> componentStats = new HashMap<>();
        for (Object[] row : requestRepository.countRequestsByComponent()) {
            String comp = row[0] != null ? row[0].toString() : "Unknown";
            Long count = (Long) row[1];
            componentStats.put(comp, count);
        }
        model.addAttribute("componentStats", componentStats);

        return "dashboard";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String fullName,
                                 @RequestParam String division,
                                 @RequestParam String grade,
                                 Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setFullName(fullName);
        user.setDivision(division);
        user.setGrade(grade);
        userRepository.save(user);
        return "redirect:/dashboard";
    }
}
