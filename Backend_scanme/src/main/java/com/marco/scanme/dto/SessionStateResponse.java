package com.marco.scanme.dto;

import com.marco.scanme.entity.SessionStatus;

import java.time.Instant;
import java.time.LocalTime;

public record SessionStateResponse(
        boolean lessonRunning,
        Long sessionId,
        SessionStatus status,       // IDLE, ACTIVE or EXPIRED
        String token,               // null unless ACTIVE
        String moduleName,
        String groupName,
        LocalTime startTime,
        LocalTime endTime,
        Instant expiresAt,
        long presentCount,
        long totalStudents) {

    public static SessionStateResponse noLesson() {
        return new SessionStateResponse(false, null, null, null, null, null, null, null, null, 0, 0);
    }
}