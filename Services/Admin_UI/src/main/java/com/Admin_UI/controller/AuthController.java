package com.Admin_UI.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class AuthController {


    @GetMapping("/callback")
    public String callback() {
        return "auth/callback";
    }

    @GetMapping("/verify-email")
    public String verifyEmail(Model model) {
        model.addAttribute("pageTitle", "Verify Email");
        return "auth/verify-email";
    }

    @GetMapping("/session-expired")
    public String sessionExpired(Model model) {
        model.addAttribute("pageTitle", "Session Expired");
        return "auth/session-expired";
    }
}