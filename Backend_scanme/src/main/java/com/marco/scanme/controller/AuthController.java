package com.marco.scanme.controller;

import com.marco.scanme.dto.AuthResponse;
import com.marco.scanme.dto.LoginRequest;
import com.marco.scanme.dto.RegisterStudentRequest;
import com.marco.scanme.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/student")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterStudentRequest r) {
        return auth.registerStudent(r);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.loginStudent(r);
    }
}