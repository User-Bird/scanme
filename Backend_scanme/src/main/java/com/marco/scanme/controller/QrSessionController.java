package com.marco.scanme.controller;

import com.marco.scanme.dto.SessionStateResponse;
import com.marco.scanme.security.AuthUser;
import com.marco.scanme.service.QrSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/session")
@RequiredArgsConstructor
public class QrSessionController {
    private final QrSessionService service;
    private final Clock clock;

    @PostMapping("/generate")
    public SessionStateResponse generate(@AuthenticationPrincipal AuthUser u) {
        return service.generate(u.id());
    }

    @GetMapping("/current")
    public SessionStateResponse current(@AuthenticationPrincipal AuthUser u) {
        return service.current(u.id());
    }

    @GetMapping("/debug-time")
    public Map<String, Object> debugTime() {
        LocalDateTime now = LocalDateTime.now(clock);
        return Map.of("now", now.toString(), "day", now.getDayOfWeek().toString(),
                "zone", clock.getZone().toString());
    }
}