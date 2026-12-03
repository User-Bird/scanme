package com.marco.scanme.controller;

import com.marco.scanme.dto.AttendanceTableResponse;
import com.marco.scanme.dto.EditAttendanceRequest;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.AttendanceTableService;
import com.marco.scanme.service.ManualAttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/attendance")
@RequiredArgsConstructor
public class TeacherAttendanceController {
    private final AttendanceTableService service;
    private final ManualAttendanceService manualService;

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
    @PutMapping
    public Map<String, Integer> edit(@AuthenticationPrincipal AuthUser u,
                                     @Valid @RequestBody EditAttendanceRequest r) {
        return Map.of("updated", manualService.edit(u.id(), r));
    }
}