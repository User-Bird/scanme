package com.marco.scanme.controller;

import com.marco.scanme.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {

    @GetMapping("/api/student/ping")
    public String student(@AuthenticationPrincipal AuthUser u) {
        return "student " + u.id();
    }

    @GetMapping("/api/teacher/ping")
    public String teacher(@AuthenticationPrincipal AuthUser u) {
        return "teacher " + u.id();
    }
}