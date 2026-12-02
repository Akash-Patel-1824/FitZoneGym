package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Trainer;
import com.fitzone.fitzone.repository.TrainerRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrainerController {

    private final TrainerRepository trainerRepository;

    public TrainerController(
            TrainerRepository trainerRepository) {

        this.trainerRepository = trainerRepository;
    }

    // Trainer Dashboard
    @GetMapping("/trainer/dashboard")
    public String trainerDashboard(
            Authentication authentication,
            Model model) {

        // Get logged-in trainer email
        String trainerEmail = authentication.getName();

        // Find trainer details
        Trainer trainer = trainerRepository
                .findByEmailIgnoreCase(trainerEmail)
                .orElse(null);

        // Get trainer name
        String trainerName = trainer != null
                ? trainer.getFullName()
                : trainerEmail;

        // Send trainer details to dashboard
        model.addAttribute("trainerName", trainerName);
        model.addAttribute("trainerEmail", trainerEmail);

        return "trainer-dashboard";
    }
}