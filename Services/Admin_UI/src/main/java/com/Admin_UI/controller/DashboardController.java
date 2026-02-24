package com.Admin_UI.controller;


import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ROOT_ADMIN"))) {
            return "redirect:/dashboard/admin";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
            return "redirect:/dashboard/instructor";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"))) {
            return "redirect:/dashboard/student";
        }

        // fallback
        return "redirect:/";
    }



    @GetMapping("/dashboard/student")
    public String studentDashboard(Model model) {
        model.addAttribute("pageTitle", "Student Dashboard");
        return "dashboard/student-dashboard";
    }

    @GetMapping("/dashboard/instructor")
    public String instructorDashboard(Model model) {
        model.addAttribute("pageTitle", "Instructor Dashboard");
        return "dashboard/instructor-dashboard";
    }

    @GetMapping("/dashboard/admin")
    public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "dashboard/admin-dashboard";
    }
}