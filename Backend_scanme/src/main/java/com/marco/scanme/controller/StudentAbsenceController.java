package com.marco.scanme.controller;

import com.marco.scanme.dto.AbsenceSummaryResponse;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.AbsenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/absences")
@RequiredArgsConstructor
public class StudentAbsenceController {
    private final AbsenceService service;

    @GetMapping
    public AbsenceSummaryResponse get(@AuthenticationPrincipal AuthUser u) {
        return service.forStudent(u.id());
    }
}