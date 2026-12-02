package com.fitzone.fitzone;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/enquiries")
public class AdminEnquiryController {

    private final EnquiryRepository enquiryRepository;

    public AdminEnquiryController(
            EnquiryRepository enquiryRepository) {

        this.enquiryRepository = enquiryRepository;
    }

    // Display all enquiries in ID order
    @GetMapping
    public String viewEnquiries(Model model) {

        model.addAttribute(
                "enquiries",
                enquiryRepository.findAll(
                        Sort.by(Sort.Direction.ASC, "id")));

        return "admin-enquiries";
    }

    // Update enquiry status only while it is PENDING
    @PostMapping("/{id}/status")
    public String updateEnquiryStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enquiry not found"));

        // Status can only be updated once from PENDING
        if (!"PENDING".equalsIgnoreCase(enquiry.getStatus())) {
            return "redirect:/admin/enquiries?alreadyUpdated";
        }

        // Allowed status changes
        if (!status.equals("CONTACTED")
                && !status.equals("NOT_INTERESTED")) {

            return "redirect:/admin/enquiries?error";
        }

        enquiry.setStatus(status);

        enquiryRepository.save(enquiry);

        return "redirect:/admin/enquiries?updated";
    }
}