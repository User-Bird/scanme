package com.marco.scanme.controller;

import com.marco.scanme.dto.ChangePasswordRequest;
import com.marco.scanme.dto.StudentProfileResponse;
import com.marco.scanme.dto.UpdateStudentRequest;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.StudentProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentProfileController {
    private final StudentProfileService service;

    @GetMapping("/profile")
    public StudentProfileResponse get(@AuthenticationPrincipal AuthUser u) {
        return service.get(u.id());
    }

    @PutMapping("/profile")
    public StudentProfileResponse update(@AuthenticationPrincipal AuthUser u,
                                         @Valid @RequestBody UpdateStudentRequest r) {
        return service.update(u.id(), r);
    }

    @PutMapping("/password")
    public Map<String, String> password(@AuthenticationPrincipal AuthUser u,
                                        @Valid @RequestBody ChangePasswordRequest r) {
        service.changePassword(u.id(), r);
        return Map.of("message", "Password changed");
    }
}