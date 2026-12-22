package com.capgemini.appointment.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/users-ui")
    public String users() {
        return "users";
    }

    @GetMapping("/doctors-ui")
    public String doctors() {
        return "doctors";
    }

    @GetMapping("/appointments-ui")
    public String bookAppointment() {
        return "appointments";
    }

    @GetMapping("/appointments-list-ui")
    public String appointmentsList() {
        return "appointments-list";
    }

    @GetMapping("/ai-ui")
    public String aiAssistant() {
        return "ai";
    }
}
