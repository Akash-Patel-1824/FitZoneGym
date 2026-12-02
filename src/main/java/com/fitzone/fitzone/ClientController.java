package com.fitzone.fitzone;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ClientController {

    @GetMapping("/client/dashboard")
    public String clientDashboard() {
        return "client-dashboard";
    }
}