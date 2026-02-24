package com.Admin_UI.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
public class PublicController {

    @GetMapping({"/", "/home", "/index"})
    public String home(Model model) {
        model.addAttribute("pageTitle", "Learn Without Limits - LearnHub");
        return "public/index";
    }

    @GetMapping("/public/courses")
    public String courses(Model model) {
        model.addAttribute("pageTitle", "Courses - LearnHub");
        return "public/courses";
    }

    @GetMapping("/public/courses/{id}")
    public String courseDetails(@PathVariable String id, Model model) {
        model.addAttribute("pageTitle", "Course Details - LearnHub");
        model.addAttribute("courseId", id);
        return "public/course-details";
    }

    @GetMapping("/public/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us - LearnHub");
        return "public/about";
    }

    @GetMapping("/public/contact")
    public String contact(Model model) {
        model.addAttribute("pageTitle", "Contact Us - LearnHub");
        return "public/contact";
    }

    @GetMapping("/auth/login")
    public String login(Model model) {
        model.addAttribute("pageTitle", "Login - LearnHub");
        return "auth/login-redirect";
    }

}