package com.marco.scanme.repository;

import com.marco.scanme.entity.Attendance;
import com.marco.scanme.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findBySessionId(Long sessionId);
    long countBySessionIdAndStatus(Long sessionId, AttendanceStatus status);
    Optional<Attendance> findByStudentIdAndSessionId(Long studentId, Long sessionId);
    List<Attendance> findBySessionIdIn(Collection<Long> sessionIds);
}