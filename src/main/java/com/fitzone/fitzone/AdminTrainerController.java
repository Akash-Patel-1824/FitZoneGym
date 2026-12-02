package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Trainer;
import com.fitzone.fitzone.model.User;
import com.fitzone.fitzone.repository.TrainerRepository;
import com.fitzone.fitzone.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/trainers")
public class AdminTrainerController {

    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;

    public AdminTrainerController(
            TrainerRepository trainerRepository,
            UserRepository userRepository) {

        this.trainerRepository = trainerRepository;
        this.userRepository = userRepository;
    }

    // Display all trainers
    @GetMapping
    public String listTrainers(Model model) {
        model.addAttribute("trainers", trainerRepository.findAll());
        return "trainers";
    }

    // Open Add Trainer form
    @GetMapping("/add")
    public String addTrainerForm(Model model) {
        model.addAttribute("trainer", new Trainer());
        return "trainer-form";
    }

    // Save new or edited trainer
    @PostMapping("/save")
    public String saveTrainer(@ModelAttribute Trainer trainer) {

        if (trainer.getStatus() == null ||
                trainer.getStatus().isBlank()) {
            trainer.setStatus("ACTIVE");
        }

        trainer.setStatus(trainer.getStatus().trim().toUpperCase());

        // Normalize email
        if (trainer.getEmail() != null) {
            trainer.setEmail(
                    trainer.getEmail().trim().toLowerCase());
        }

        // Save trainer details
        Trainer savedTrainer = trainerRepository.save(trainer);

        // Synchronize trainer login account status
        userRepository.findByEmail(savedTrainer.getEmail())
                .ifPresent(user -> {

                    user.setFullName(savedTrainer.getFullName());

                    boolean trainerActive = "ACTIVE".equalsIgnoreCase(
                            savedTrainer.getStatus());

                    user.setActive(trainerActive);

                    userRepository.save(user);
                });

        return "redirect:/admin/trainers";
    }

    // Open Edit Trainer form
    @GetMapping("/edit/{id}")
    public String editTrainer(
            @PathVariable Long id,
            Model model) {

        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        model.addAttribute("trainer", trainer);

        return "trainer-form";
    }

    // Delete trainer
    @PostMapping("/delete/{id}")
    public String deleteTrainer(@PathVariable Long id) {

        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        // Disable trainer login instead of deleting the user account
        userRepository.findByEmail(trainer.getEmail())
                .ifPresent(user -> {
                    user.setActive(false);
                    userRepository.save(user);
                });

        trainerRepository.deleteById(id);

        return "redirect:/admin/trainers";
    }
}