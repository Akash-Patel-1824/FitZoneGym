package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Attendance;
import com.fitzone.fitzone.model.Member;
import com.fitzone.fitzone.repository.AttendanceRepository;
import com.fitzone.fitzone.repository.MemberRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trainer/attendance")
public class TrainerAttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;

    public TrainerAttendanceController(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository) {

        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
    }

    // Today's attendance page
    @GetMapping
    public String attendancePage(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String trainerEmail = authentication.getName();
        LocalDate today = LocalDate.now();

        List<Member> members = memberRepository.findByTrainerEmailIgnoreCase(
                trainerEmail);

        List<Attendance> todayAttendance = attendanceRepository
                .findByTrainerEmailIgnoreCaseAndAttendanceDateOrderByIdDesc(
                        trainerEmail,
                        today);

        Map<Long, Attendance> attendanceMap = new HashMap<>();

        for (Attendance attendance : todayAttendance) {
            attendanceMap.put(
                    attendance.getMemberId(),
                    attendance);
        }

        model.addAttribute("members", members);
        model.addAttribute("attendanceMap", attendanceMap);
        model.addAttribute("today", today);
        model.addAttribute("trainerEmail", trainerEmail);

        return "trainer-attendance";
    }

    // Mark member check-in
    @PostMapping("/check-in/{memberId}")
    public String checkIn(
            @PathVariable Long memberId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String trainerEmail = authentication.getName();
        LocalDate today = LocalDate.now();

        Member member = memberRepository.findById(memberId)
                .orElse(null);

        if (member == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Member not found.");

            return "redirect:/trainer/attendance";
        }

        // Verify member belongs to logged-in trainer
        if (member.getTrainerEmail() == null ||
                !member.getTrainerEmail()
                        .equalsIgnoreCase(trainerEmail)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "You cannot mark attendance for this member.");

            return "redirect:/trainer/attendance";
        }

        // Only active members can check in
        if (member.getStatus() == null ||
                !member.getStatus().equalsIgnoreCase("ACTIVE")) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Only active members can check in.");

            return "redirect:/trainer/attendance";
        }

        Attendance attendance = attendanceRepository
                .findByMemberIdAndAttendanceDate(
                        memberId,
                        today)
                .orElse(null);

        if (attendance != null &&
                attendance.getCheckInTime() != null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Attendance already marked for today.");

            return "redirect:/trainer/attendance";
        }

        if (attendance == null) {
            attendance = new Attendance();

            attendance.setMemberId(member.getId());
            attendance.setMemberName(member.getFullName());
            attendance.setMemberEmail(member.getEmail());
            attendance.setTrainerEmail(trainerEmail);
            attendance.setAttendanceDate(today);
        }

        attendance.setCheckInTime(
                LocalTime.now().withSecond(0).withNano(0));

        attendance.setStatus("PRESENT");

        attendanceRepository.save(attendance);

        redirectAttributes.addFlashAttribute(
                "success",
                member.getFullName()
                        + " checked in successfully.");

        return "redirect:/trainer/attendance";
    }

    // Mark member check-out
    @PostMapping("/check-out/{memberId}")
    public String checkOut(
            @PathVariable Long memberId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String trainerEmail = authentication.getName();
        LocalDate today = LocalDate.now();

        Member member = memberRepository.findById(memberId)
                .orElse(null);

        if (member == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Member not found.");

            return "redirect:/trainer/attendance";
        }

        // Verify member belongs to logged-in trainer
        if (member.getTrainerEmail() == null ||
                !member.getTrainerEmail()
                        .equalsIgnoreCase(trainerEmail)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "You cannot update this member's attendance.");

            return "redirect:/trainer/attendance";
        }

        Attendance attendance = attendanceRepository
                .findByMemberIdAndAttendanceDate(
                        memberId,
                        today)
                .orElse(null);

        if (attendance == null ||
                attendance.getCheckInTime() == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Please check in the member first.");

            return "redirect:/trainer/attendance";
        }

        if (attendance.getCheckOutTime() != null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Member has already checked out.");

            return "redirect:/trainer/attendance";
        }

        attendance.setCheckOutTime(
                LocalTime.now().withSecond(0).withNano(0));

        attendanceRepository.save(attendance);

        redirectAttributes.addFlashAttribute(
                "success",
                member.getFullName()
                        + " checked out successfully.");

        return "redirect:/trainer/attendance";
    }

    // Attendance history
    @GetMapping("/history")
    public String attendanceHistory(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String trainerEmail = authentication.getName();

        List<Attendance> history = attendanceRepository
                .findByTrainerEmailIgnoreCaseOrderByAttendanceDateDesc(
                        trainerEmail);

        model.addAttribute("attendanceRecords", history);
        model.addAttribute("historyCount", history.size());
        model.addAttribute("trainerEmail", trainerEmail);

        return "trainer-attendance-history";
    }
}