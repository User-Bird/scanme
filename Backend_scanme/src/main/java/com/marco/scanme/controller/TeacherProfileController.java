package com.marco.scanme.controller;

import com.marco.scanme.dto.ChangePasswordRequest;
import com.marco.scanme.dto.TeacherProfileResponse;
import com.marco.scanme.dto.UpdateTeacherRequest;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.TeacherProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherProfileController {
    private final TeacherProfileService service;

    @GetMapping("/profile")
    public TeacherProfileResponse get(@AuthenticationPrincipal AuthUser u) {
        return service.get(u.id());
    }

    @PutMapping("/profile")
    public TeacherProfileResponse update(@AuthenticationPrincipal AuthUser u,
                                         @Valid @RequestBody UpdateTeacherRequest r) {
        return service.update(u.id(), r);
    }

    @PutMapping("/password")
    public Map<String, String> password(@AuthenticationPrincipal AuthUser u,
                                        @Valid @RequestBody ChangePasswordRequest r) {
        service.changePassword(u.id(), r);
        return Map.of("message", "Password changed");
    }
}