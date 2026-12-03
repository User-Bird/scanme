package com.marco.scanme.controller;

import com.marco.scanme.dto.AttendanceTableResponse;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.AttendanceTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/teacher/attendance")
@RequiredArgsConstructor
public class TeacherAttendanceController {
    private final AttendanceTableService service;

    @GetMapping
    public AttendanceTableResponse table(
            @AuthenticationPrincipal AuthUser u,
            @RequestParam("assignmentId") Long assignmentId,
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.table(u.id(), assignmentId, from, to);
    }
}