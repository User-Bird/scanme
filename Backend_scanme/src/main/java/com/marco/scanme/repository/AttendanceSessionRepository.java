package com.marco.scanme.repository;

import com.marco.scanme.entity.AttendanceSession;
import com.marco.scanme.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySlotIdAndSessionDate(Long slotId, LocalDate date);
    Optional<AttendanceSession> findByCurrentToken(String token);
    List<AttendanceSession> findByStatus(SessionStatus status);
}