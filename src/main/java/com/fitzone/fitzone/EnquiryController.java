package com.fitzone.fitzone;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class EnquiryController {

    private final EnquiryRepository enquiryRepository;

    public EnquiryController(EnquiryRepository enquiryRepository) {
        this.enquiryRepository = enquiryRepository;
    }

    @GetMapping("/enquiry")
    public String showEnquiryForm(Model model) {
        model.addAttribute("enquiry", new Enquiry());
        return "enquiry";
    }

    @PostMapping("/enquiry")
    public String submitEnquiry(@ModelAttribute Enquiry enquiry,
            Model model) {

        if (enquiry.getFullName() == null
                || enquiry.getFullName().isBlank()
                || enquiry.getPhone() == null
                || enquiry.getPhone().isBlank()) {

            model.addAttribute("enquiry", enquiry);
            model.addAttribute("error",
                    "Please enter your name and phone number.");

            return "enquiry";
        }

        enquiry.setStatus("PENDING");
        enquiryRepository.save(enquiry);

        return "redirect:/enquiry?success";
    }
}