package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Member;
import com.fitzone.fitzone.repository.MemberRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class TrainerMembersController {

    private final MemberRepository memberRepository;

    public TrainerMembersController(
            MemberRepository memberRepository) {

        this.memberRepository = memberRepository;
    }

    // Show only members assigned to the logged-in trainer
    @GetMapping("/trainer/members")
    public String viewMembers(
            Authentication authentication,
            Model model) {

        // Logged-in trainer email
        String trainerEmail = authentication.getName();

        // Find members assigned to this trainer
        List<Member> assignedMembers = memberRepository.findByTrainerEmailIgnoreCase(
                trainerEmail);

        // Send details to HTML page
        model.addAttribute("memberList", assignedMembers);
        model.addAttribute("trainerEmail", trainerEmail);
        model.addAttribute("memberCount", assignedMembers.size());

        return "trainer-members";
    }
}