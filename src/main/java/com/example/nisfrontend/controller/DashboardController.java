package com.example.nisfrontend.controller;

import com.example.nisfrontend.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/sites/{id}/dashboard")
    public String dashboard(@PathVariable Long id, Model model) {
        model.addAttribute("dashboard", dashboardService.getDashboard(id));
        return "dashboard";
    }
}