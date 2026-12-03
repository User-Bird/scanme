package com.marco.scanme.controller;

import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.ScanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.marco.scanme.dto.ScanRequest;
import com.marco.scanme.dto.ScanResponse;

@RestController
@RequestMapping("/api/student/scan")
@RequiredArgsConstructor
public class StudentScanController {
    private final ScanService service;

    @PostMapping
    public ScanResponse scan(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody ScanRequest r) {
        return service.scan(u.id(), r.token());
    }
}