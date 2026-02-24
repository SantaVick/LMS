package com.Admin_UI.controller;

import com.Admin_UI.dto.DiscussionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("/student/discussions")
@RequiredArgsConstructor
public class StudentDiscussionController {

    private final RestTemplate restTemplate;

    @PostMapping("/create")
    public String createDiscussion(DiscussionRequest request) {

        restTemplate.postForObject(
                "http://localhost:8222/api/discussions",
                request,
                Void.class
        );

        return "redirect:/student/discussions";
    }
}
