package com.fitzone.fitzone;

import com.fitzone.fitzone.model.MembershipPlan;
import com.fitzone.fitzone.repository.MembershipPlanRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/membership-plans")
public class AdminMembershipPlanController {

    private final MembershipPlanRepository membershipPlanRepository;

    public AdminMembershipPlanController(
            MembershipPlanRepository membershipPlanRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
    }

    // Show all membership plans in ID ascending order
    @GetMapping
    public String listPlans(Model model) {

        model.addAttribute(
                "plans",
                membershipPlanRepository.findAll(
                        Sort.by(Sort.Direction.ASC, "id")));

        return "membership-plans";
    }

    // Open Add Plan form
    @GetMapping("/add")
    public String addPlan(Model model) {

        MembershipPlan plan = new MembershipPlan();

        plan.setStatus("ACTIVE");

        model.addAttribute("plan", plan);
        model.addAttribute("formTitle", "Add New Membership Plan");

        return "membership-plan-form";
    }

    // Open Edit Plan form
    @GetMapping("/edit/{id}")
    public String editPlan(
            @PathVariable Long id,
            Model model) {

        MembershipPlan plan = membershipPlanRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid membership plan ID: " + id));

        model.addAttribute("plan", plan);
        model.addAttribute("formTitle", "Edit Membership Plan");

        return "membership-plan-form";
    }

    // Save new or updated plan
    @PostMapping("/save")
    public String savePlan(
            @ModelAttribute("plan") MembershipPlan plan) {

        if (plan.getStatus() == null ||
                plan.getStatus().isBlank()) {
            plan.setStatus("ACTIVE");
        }

        membershipPlanRepository.save(plan);

        return "redirect:/admin/membership-plans";
    }

    // Delete membership plan
    @PostMapping("/delete/{id}")
    public String deletePlan(
            @PathVariable Long id) {

        membershipPlanRepository.deleteById(id);

        return "redirect:/admin/membership-plans";
    }
}