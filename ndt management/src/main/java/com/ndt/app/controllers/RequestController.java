package com.ndt.app.controllers;

import com.ndt.app.models.NdtAttachment;
import com.ndt.app.models.NdtRequest;
import com.ndt.app.models.User;
import com.ndt.app.repositories.UserRepository;
import com.ndt.app.services.DropdownService;
import com.ndt.app.services.RequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.UUID;

@Controller
@RequestMapping("/request")
public class RequestController {

    private final RequestService requestService;
    private final DropdownService dropdownService;
    private final UserRepository userRepository;

    public RequestController(RequestService requestService,
                             DropdownService dropdownService,
                             UserRepository userRepository) {
        this.requestService = requestService;
        this.dropdownService = dropdownService;
        this.userRepository = userRepository;
    }

    @GetMapping("/new")
    public String newRequestForm(Model model, Principal principal) {
        model.addAttribute("request", new NdtRequest());
        model.addAttribute("components", dropdownService.getComponents());
        
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        if (user != null) {
            model.addAttribute("defaultIndenterName", user.getFullName());
            model.addAttribute("defaultIndenterDivision", user.getDivision());
            model.addAttribute("defaultIndenterMail", user.getEmail());
        }
        
        return "request-form";
    }

    @PostMapping("/save")
    public String saveRequest(@ModelAttribute NdtRequest ndtRequest,
                              @RequestParam(value = "files", required = false) MultipartFile[] files,
                              @RequestParam(value = "submitAction", required = false) String submitAction,
                              Principal principal) throws IOException {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Save attachments if any
        if (files != null && files.length > 0) {
            ndtRequest.setAttachments(new ArrayList<>());
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String uploadDir = System.getProperty("user.dir") + "/uploads/";
                    File dir = new File(uploadDir);
                    if (!dir.exists()) dir.mkdirs();

                    String fileExtension = getFileExtension(file.getOriginalFilename());
                    String targetFileName = UUID.randomUUID().toString() + "." + fileExtension;
                    File dest = new File(uploadDir + targetFileName);
                    file.transferTo(dest);

                    NdtAttachment attachment = new NdtAttachment(
                            file.getOriginalFilename(),
                            file.getContentType(),
                            dest.getAbsolutePath(),
                            ndtRequest
                    );
                    ndtRequest.getAttachments().add(attachment);
                }
            }
        }

        NdtRequest saved;
        if (ndtRequest.getId() == null) {
            saved = requestService.createDraftRequest(ndtRequest, user);
        } else {
            saved = requestService.updateRequest(ndtRequest);
        }

        if ("submit".equalsIgnoreCase(submitAction)) {
            requestService.submitRequest(saved.getId());
        }

        return "redirect:/dashboard";
    }

    @GetMapping("/edit/{id}")
    public String editRequestForm(@PathVariable Long id, Model model) {
        NdtRequest ndtRequest = requestService.getRequestById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + id));

        if (!"SAVED".equalsIgnoreCase(ndtRequest.getStatus()) && !"REVERTED".equalsIgnoreCase(ndtRequest.getStatus())) {
            return "redirect:/dashboard?error=CannotEditSubmittedRequest";
        }

        model.addAttribute("request", ndtRequest);
        model.addAttribute("components", dropdownService.getComponents());
        return "request-form";
    }

    @GetMapping("/details/{id}")
    public String requestDetails(@PathVariable Long id, Model model) {
        NdtRequest ndtRequest = requestService.getRequestById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + id));
        model.addAttribute("request", ndtRequest);
        return "request-details";
    }

    @PostMapping("/submit/{id}")
    public String submitRequestDirectly(@PathVariable Long id) {
        requestService.submitRequest(id);
        return "redirect:/dashboard";
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "bin";
        int index = filename.lastIndexOf('.');
        return index == -1 ? "bin" : filename.substring(index + 1);
    }
}
