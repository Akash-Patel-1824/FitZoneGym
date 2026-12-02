package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Trainer;
import com.fitzone.fitzone.repository.TrainerRepository;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrainerProfileController {

    private final TrainerRepository trainerRepository;

    public TrainerProfileController(
            TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/trainer/profile")
    public String trainerProfile(
            Principal principal,
            Model model) {

        String email = principal.getName();

        Trainer trainer = trainerRepository
                .findByEmail(email)
                .orElse(null);

        if (trainer == null) {
            model.addAttribute(
                    "message",
                    "Trainer profile not found. Please contact Admin.");

            return "trainer-profile";
        }

        model.addAttribute("trainer", trainer);

        return "trainer-profile";
    }
}