package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Member;
import com.fitzone.fitzone.model.Trainer;
import com.fitzone.fitzone.model.MembershipPlan;

import com.fitzone.fitzone.repository.MemberRepository;
import com.fitzone.fitzone.repository.TrainerRepository;
import com.fitzone.fitzone.repository.MembershipPlanRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/members")
public class MemberController {

        private final MemberRepository memberRepository;
        private final TrainerRepository trainerRepository;
        private final MembershipPlanRepository membershipPlanRepository;
        private final EnquiryRepository enquiryRepository;

        public MemberController(
                        MemberRepository memberRepository,
                        TrainerRepository trainerRepository,
                        MembershipPlanRepository membershipPlanRepository,
                        EnquiryRepository enquiryRepository) {

                this.memberRepository = memberRepository;
                this.trainerRepository = trainerRepository;
                this.membershipPlanRepository = membershipPlanRepository;
                this.enquiryRepository = enquiryRepository;
        }

        // Display all members
        @GetMapping
        public String listMembers(Model model) {

                List<Member> members = memberRepository.findAll()
                                .stream()
                                .sorted(Comparator.comparing(Member::getId))
                                .toList();

                model.addAttribute("members", members);

                return "members";
        }

        // Open Add Member form
        @GetMapping("/add")
        public String addMemberForm(Model model) {

                model.addAttribute("member", new Member());

                loadDropdowns(model);

                return "member-form";
        }

        // Open Add Member form from enquiry
        @GetMapping("/add-from-enquiry/{id}")
        public String addMemberFromEnquiry(
                        @PathVariable Long id,
                        Model model) {

                Enquiry enquiry = enquiryRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Enquiry not found"));

                if ("REGISTERED".equalsIgnoreCase(enquiry.getStatus())
                                || "NOT_INTERESTED".equalsIgnoreCase(enquiry.getStatus())) {
                        return "redirect:/admin/enquiries";
                }

                Member member = new Member();

                member.setFullName(enquiry.getFullName());
                member.setEmail(enquiry.getEmail());
                member.setPhone(enquiry.getPhone());
                member.setMembershipPlan(enquiry.getInterestedPlan());
                member.setStatus("ACTIVE");

                model.addAttribute("member", member);
                model.addAttribute("enquiryId", enquiry.getId());

                loadDropdowns(model);

                return "member-form";
        }

        // Open Edit Member form
        @GetMapping("/edit/{id}")
        public String editMemberForm(
                        @PathVariable Long id,
                        Model model) {

                Member member = memberRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Member not found"));

                model.addAttribute("member", member);

                loadDropdowns(model);

                return "member-form";
        }

        // Save Member
        @PostMapping("/save")
        public String saveMember(
                        @ModelAttribute Member member,
                        @RequestParam(required = false) Long enquiryId) {

                if (member.getStatus() == null
                                || member.getStatus().isBlank()) {
                        member.setStatus("ACTIVE");
                }

                if (member.getMembershipPlan() != null
                                && !member.getMembershipPlan().isBlank()) {

                        MembershipPlan plan = membershipPlanRepository.findAll()
                                        .stream()
                                        .filter(p -> p.getPlanName()
                                                        .equalsIgnoreCase(member.getMembershipPlan()))
                                        .findFirst()
                                        .orElse(null);

                        if (plan != null) {
                                member.setMembershipFee(plan.getFee());
                        }
                }

                memberRepository.save(member);

                if (enquiryId != null) {

                        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                                        .orElseThrow(() -> new RuntimeException("Enquiry not found"));

                        enquiry.setStatus("REGISTERED");
                        enquiryRepository.save(enquiry);
                }

                return "redirect:/admin/members";
        }

        // Open Membership Renewal form
        @GetMapping("/renew/{id}")
        public String renewMemberForm(
                        @PathVariable Long id,
                        Model model) {

                Member member = memberRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Member not found"));

                model.addAttribute("member", member);

                loadDropdowns(model);

                return "membership-renewal";
        }

        // Process Membership Renewal
        @PostMapping("/renew/{id}")
        public String renewMembership(
                        @PathVariable Long id,
                        @RequestParam String membershipPlan) {

                Member member = memberRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Member not found"));

                MembershipPlan selectedPlan = membershipPlanRepository.findAll()
                                .stream()
                                .filter(p -> p.getPlanName() != null)
                                .filter(p -> p.getPlanName()
                                                .equalsIgnoreCase(membershipPlan))
                                .filter(p -> "ACTIVE".equalsIgnoreCase(
                                                p.getStatus()))
                                .findFirst()
                                .orElse(null);

                if (selectedPlan == null
                                || selectedPlan.getDurationMonths() <= 0) {
                        return "redirect:/admin/members/renew/" + id + "?error";
                }

                LocalDate today = LocalDate.now();

                LocalDate renewalStartDate = today;

                if (member.getExpiryDate() != null
                                && member.getExpiryDate().isAfter(today)) {
                        renewalStartDate = member.getExpiryDate();
                }

                LocalDate newExpiryDate = renewalStartDate
                                .plusMonths(selectedPlan.getDurationMonths());

                member.setMembershipPlan(selectedPlan.getPlanName());
                member.setMembershipFee(selectedPlan.getFee());
                member.setExpiryDate(newExpiryDate);
                member.setStatus("ACTIVE");

                memberRepository.save(member);

                return "redirect:/admin/members?renewed";
        }

        // Delete Member
        @PostMapping("/delete/{id}")
        public String deleteMember(
                        @PathVariable Long id) {

                memberRepository.deleteById(id);

                return "redirect:/admin/members";
        }

        // Load active trainers and membership plans
        private void loadDropdowns(Model model) {

                List<Trainer> trainerList = trainerRepository.findAll()
                                .stream()
                                .filter(t -> "ACTIVE".equalsIgnoreCase(
                                                t.getStatus()))
                                .filter(t -> t.getEmail() != null)
                                .collect(Collectors.toMap(
                                                t -> t.getEmail()
                                                                .trim()
                                                                .toLowerCase(Locale.ROOT),
                                                Function.identity(),
                                                (first, second) -> first))
                                .values()
                                .stream()
                                .toList();

                Map<String, MembershipPlan> uniquePlans = membershipPlanRepository.findAll()
                                .stream()
                                .filter(p -> "ACTIVE".equalsIgnoreCase(
                                                p.getStatus()))
                                .filter(p -> p.getPlanName() != null)
                                .collect(Collectors.toMap(
                                                p -> p.getPlanName()
                                                                .trim()
                                                                .toLowerCase(Locale.ROOT),
                                                Function.identity(),
                                                (first, second) -> first));

                List<MembershipPlan> planList = uniquePlans.values()
                                .stream()
                                .sorted(Comparator.comparing(
                                                MembershipPlan::getDurationMonths))
                                .toList();

                model.addAttribute("trainerList", trainerList);
                model.addAttribute("planList", planList);
        }
}