package com.fitzone.fitzone;

import com.fitzone.fitzone.repository.TrainerRepository;
import com.fitzone.fitzone.repository.MembershipPlanRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class MemberFormOptions {

    private final TrainerRepository trainerRepository;
    private final MembershipPlanRepository membershipPlanRepository;

    public MemberFormOptions(
            TrainerRepository trainerRepository,
            MembershipPlanRepository membershipPlanRepository) {
        this.trainerRepository = trainerRepository;
        this.membershipPlanRepository = membershipPlanRepository;
    }

    @ModelAttribute
    public void addMemberFormOptions(Model model) {

        var trainers = trainerRepository.findAll();

        model.addAttribute("trainerList", trainers);
        model.addAttribute("planList", membershipPlanRepository.findAll());

        Map<String, String> trainerNameMap = trainers.stream()
                .collect(Collectors.toMap(
                        trainer -> trainer.getEmail(),
                        trainer -> trainer.getFullName(),
                        (first, second) -> first));

        model.addAttribute("trainerNameMap", trainerNameMap);
    }
}