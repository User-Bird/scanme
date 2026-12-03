package com.marco.scanme.controller;

import com.marco.scanme.dto.AuthResponse;
import com.marco.scanme.dto.CodeRequest;
import com.marco.scanme.dto.LoginRequest;
import com.marco.scanme.dto.RegisterTeacherRequest;
import com.marco.scanme.service.TeacherAuthService;
import com.marco.scanme.service.TeacherCodeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/teacher")
@RequiredArgsConstructor
public class TeacherAuthController {
    private final TeacherAuthService service;
    private final TeacherCodeService codeService;

    @PostMapping("/verify-code")
    public Map<String, Boolean> verify(@Valid @RequestBody CodeRequest r, HttpServletRequest req) {
        codeService.check(req.getRemoteAddr(), r.code());
        return Map.of("valid", true);
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterTeacherRequest r, HttpServletRequest req) {
        return service.register(r, req.getRemoteAddr());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return service.login(r);
    }
}