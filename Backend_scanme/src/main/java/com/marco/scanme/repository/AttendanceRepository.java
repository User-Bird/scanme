package com.marco.scanme.repository;

import com.marco.scanme.entity.Attendance;
import com.marco.scanme.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findBySessionId(Long sessionId);
    long countBySessionIdAndStatus(Long sessionId, AttendanceStatus status);
}