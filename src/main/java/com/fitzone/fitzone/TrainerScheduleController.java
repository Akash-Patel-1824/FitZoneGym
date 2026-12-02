package com.fitzone.fitzone;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrainerScheduleController {

    @GetMapping("/trainer/schedule")
    public String trainerSchedule() {
        return "trainer-schedule";
    }
}