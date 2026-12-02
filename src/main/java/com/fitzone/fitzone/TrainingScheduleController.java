package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Member;
import com.fitzone.fitzone.model.Trainer;
import com.fitzone.fitzone.model.TrainingSchedule;

import com.fitzone.fitzone.repository.MemberRepository;
import com.fitzone.fitzone.repository.TrainerRepository;
import com.fitzone.fitzone.repository.TrainingScheduleRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Locale;

@Controller
public class TrainingScheduleController {

    private final TrainingScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;

    public TrainingScheduleController(
            TrainingScheduleRepository scheduleRepository,
            MemberRepository memberRepository,
            TrainerRepository trainerRepository) {

        this.scheduleRepository = scheduleRepository;
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
    }

    // ==========================================
    // ADMIN - TRAINING SCHEDULE
    // ==========================================

    @GetMapping("/admin/training-schedule")
    public String adminTrainingSchedule(Model model) {

        loadAdminData(model);

        model.addAttribute(
                "schedule",
                new TrainingSchedule());

        return "admin-training-schedule";
    }

    // Create schedule
    @PostMapping("/admin/training-schedule/save")
    public String saveSchedule(
            @ModelAttribute TrainingSchedule schedule,
            RedirectAttributes redirectAttributes) {

        if (schedule.getSessionName() == null
                || schedule.getSessionName().trim().isEmpty()
                || schedule.getSessionDate() == null
                || schedule.getStartTime() == null
                || schedule.getDurationMinutes() <= 0) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter all required schedule details.");

            return "redirect:/admin/training-schedule";
        }

        String memberEmail = normalizeEmail(
                schedule.getMemberEmail());

        String trainerEmail = normalizeEmail(
                schedule.getTrainerEmail());

        Member member = memberRepository
                .findByEmail(memberEmail)
                .orElse(null);

        Trainer trainer = trainerRepository
                .findByEmailIgnoreCase(trainerEmail)
                .orElse(null);

        if (member == null || trainer == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a valid member and trainer.");

            return "redirect:/admin/training-schedule";
        }

        schedule.setMemberName(member.getFullName());
        schedule.setMemberEmail(member.getEmail());

        schedule.setTrainerName(trainer.getFullName());
        schedule.setTrainerEmail(trainer.getEmail());

        schedule.setStatus("SCHEDULED");
        schedule.setCompletedAt(null);

        scheduleRepository.save(schedule);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Training schedule created successfully.");

        return "redirect:/admin/training-schedule";
    }

    // Edit schedule page
    @GetMapping("/admin/training-schedule/{id}/edit")
    public String editSchedule(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        TrainingSchedule schedule = scheduleRepository
                .findById(id)
                .orElse(null);

        if (schedule == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Training schedule not found.");

            return "redirect:/admin/training-schedule";
        }

        loadAdminData(model);
        model.addAttribute("schedule", schedule);
        model.addAttribute("editMode", true);

        return "admin-training-schedule";
    }

    // Update schedule
    @PostMapping("/admin/training-schedule/{id}/update")
    public String updateSchedule(
            @PathVariable Long id,
            @ModelAttribute TrainingSchedule form,
            RedirectAttributes redirectAttributes) {

        TrainingSchedule existing = scheduleRepository
                .findById(id)
                .orElse(null);

        if (existing == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Training schedule not found.");

            return "redirect:/admin/training-schedule";
        }

        String memberEmail = normalizeEmail(
                form.getMemberEmail());

        String trainerEmail = normalizeEmail(
                form.getTrainerEmail());

        Member member = memberRepository
                .findByEmail(memberEmail)
                .orElse(null);

        Trainer trainer = trainerRepository
                .findByEmailIgnoreCase(trainerEmail)
                .orElse(null);

        if (member == null || trainer == null
                || form.getSessionDate() == null
                || form.getStartTime() == null
                || form.getDurationMinutes() <= 0) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter valid schedule details.");

            return "redirect:/admin/training-schedule";
        }

        existing.setSessionName(form.getSessionName());
        existing.setTrainingType(form.getTrainingType());

        existing.setMemberName(member.getFullName());
        existing.setMemberEmail(member.getEmail());

        existing.setTrainerName(trainer.getFullName());
        existing.setTrainerEmail(trainer.getEmail());

        existing.setSessionDate(form.getSessionDate());
        existing.setStartTime(form.getStartTime());
        existing.setDurationMinutes(form.getDurationMinutes());
        existing.setNotes(form.getNotes());

        // Keep completion status if already completed
        if (!"COMPLETED".equalsIgnoreCase(existing.getStatus())) {
            existing.setStatus("SCHEDULED");
            existing.setCompletedAt(null);
        }

        scheduleRepository.save(existing);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Training schedule updated successfully.");

        return "redirect:/admin/training-schedule";
    }

    // Delete schedule
    @PostMapping("/admin/training-schedule/{id}/delete")
    public String deleteSchedule(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (scheduleRepository.existsById(id)) {

            scheduleRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Training schedule deleted successfully.");

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Training schedule not found.");
        }

        return "redirect:/admin/training-schedule";
    }

    // ==========================================
    // TRAINER - ASSIGNED SCHEDULES
    // ==========================================

    @GetMapping("/trainer/training-schedule")
    public String trainerTrainingSchedule(
            Authentication authentication,
            Model model) {

        String trainerEmail = normalizeEmail(
                authentication.getName());

        model.addAttribute(
                "schedules",
                scheduleRepository
                        .findByTrainerEmailIgnoreCaseOrderBySessionDateAscStartTimeAsc(
                                trainerEmail));

        return "trainer-training-schedule";
    }

    // Trainer marks training completed
    @PostMapping("/trainer/training-schedule/{id}/complete")
    public String completeTraining(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String trainerEmail = normalizeEmail(
                authentication.getName());

        TrainingSchedule schedule = scheduleRepository
                .findById(id)
                .orElse(null);

        if (schedule == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Training session not found.");

            return "redirect:/trainer/training-schedule";
        }

        // Only the assigned trainer can complete the session
        if (!trainerEmail.equals(
                normalizeEmail(schedule.getTrainerEmail()))) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You are not assigned to this training session.");

            return "redirect:/trainer/training-schedule";
        }

        if ("CANCELLED".equalsIgnoreCase(schedule.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cancelled sessions cannot be completed.");

            return "redirect:/trainer/training-schedule";
        }

        if ("COMPLETED".equalsIgnoreCase(schedule.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This session is already completed.");

            return "redirect:/trainer/training-schedule";
        }

        schedule.setStatus("COMPLETED");
        schedule.setCompletedAt(LocalDateTime.now());

        scheduleRepository.save(schedule);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Training session marked as completed.");

        return "redirect:/trainer/training-schedule";
    }

    // ==========================================
    // CLIENT - OWN TRAINING SCHEDULE
    // ==========================================

    @GetMapping("/client/training-schedule")
    public String clientTrainingSchedule(
            Authentication authentication,
            Model model) {

        String memberEmail = normalizeEmail(
                authentication.getName());

        model.addAttribute(
                "schedules",
                scheduleRepository
                        .findByMemberEmailIgnoreCaseOrderBySessionDateAscStartTimeAsc(
                                memberEmail));

        return "client-training-schedule";
    }

    // ==========================================
    // ADMIN DATA
    // ==========================================

    private void loadAdminData(Model model) {

        model.addAttribute(
                "schedules",
                scheduleRepository
                        .findAllByOrderBySessionDateAscStartTimeAsc());

        model.addAttribute(
                "members",
                memberRepository.findAll());

        model.addAttribute(
                "trainers",
                trainerRepository.findAll());

        model.addAttribute(
                "totalSessions",
                scheduleRepository.count());

        model.addAttribute(
                "completedSessions",
                scheduleRepository.countByStatusIgnoreCase(
                        "COMPLETED"));

        model.addAttribute(
                "pendingSessions",
                scheduleRepository.countByStatusIgnoreCase(
                        "SCHEDULED"));

        model.addAttribute(
                "cancelledSessions",
                scheduleRepository.countByStatusIgnoreCase(
                        "CANCELLED"));
    }

    private String normalizeEmail(String email) {

        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}