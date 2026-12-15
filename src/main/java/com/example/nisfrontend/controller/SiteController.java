package com.example.nisfrontend.controller;

import com.example.nisfrontend.service.SiteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SiteController {
    private static final int PAGE_SIZE = 10;

    private final SiteService siteService;

    public SiteController(SiteService siteService) {
        this.siteService = siteService;
    }

    @GetMapping("/sites")
    public String sites(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(required = false) String status,
                        @RequestParam(required = false) String city,
                        Model model) {
        model.addAttribute("sitesPage", siteService.getSites(page, PAGE_SIZE, status, city));
        model.addAttribute("status", status);
        model.addAttribute("city", city);
        return "sites";
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/sites";
    }
}

