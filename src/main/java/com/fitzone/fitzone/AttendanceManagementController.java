package com.fitzone.fitzone;

import com.fitzone.fitzone.model.Attendance;
import com.fitzone.fitzone.model.Member;
import com.fitzone.fitzone.repository.AttendanceRepository;
import com.fitzone.fitzone.repository.MemberRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/attendance")
public class AttendanceManagementController {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;

    public AttendanceManagementController(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository) {

        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
    }

    // Display all attendance records
    @GetMapping
    public String listAttendance(Model model) {

        model.addAttribute(
                "attendanceList",
                attendanceRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "attendanceDate")));

        return "attendance";
    }

    // Open attendance form
    @GetMapping("/add")
    public String addAttendance(Model model) {

        model.addAttribute("attendance", new Attendance());
        loadMembers(model);

        return "attendance-form";
    }

    // Open edit attendance form
    @GetMapping("/edit/{id}")
    public String editAttendance(
            @PathVariable Long id,
            Model model) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Attendance record not found: " + id));

        model.addAttribute("attendance", attendance);
        loadMembers(model);

        return "attendance-form";
    }

    // Save attendance
    @PostMapping("/save")
    public String saveAttendance(
            @ModelAttribute("attendance") Attendance attendance,
            @RequestParam("memberEmail") String memberEmail) {

        // Find the selected member
        Member member = memberRepository.findAll()
                .stream()
                .filter(m -> m.getEmail() != null)
                .filter(m -> m.getEmail().equalsIgnoreCase(memberEmail))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Selected member not found"));

        // Use actual member details
        attendance.setMemberName(member.getFullName());
        attendance.setMemberEmail(member.getEmail());

        // Save attendance record
        attendanceRepository.save(attendance);

        return "redirect:/admin/attendance";
    }

    // Delete attendance record
    @PostMapping("/delete/{id}")
    public String deleteAttendance(@PathVariable Long id) {

        attendanceRepository.deleteById(id);

        return "redirect:/admin/attendance";
    }

    // Load members for attendance form
    private void loadMembers(Model model) {

        List<Member> memberList = memberRepository.findAll()
                .stream()
                .filter(member -> "ACTIVE".equalsIgnoreCase(member.getStatus()))
                .toList();

        model.addAttribute("memberList", memberList);
    }
}