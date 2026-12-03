package com.marco.scanme.repository;

import com.marco.scanme.entity.Attendance;
import com.marco.scanme.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findBySessionId(Long sessionId);
    long countBySessionIdAndStatus(Long sessionId, AttendanceStatus status);
    Optional<Attendance> findByStudentIdAndSessionId(Long studentId, Long sessionId);
    List<Attendance> findBySessionIdIn(Collection<Long> sessionIds);
    @Query("select a from Attendance a " +
            "join fetch a.session s join fetch s.slot sl join fetch sl.assignment asg " +
            "join fetch asg.module where a.student.id = :studentId and a.status = :status")
    List<Attendance> findWithDetails(@Param("studentId") Long studentId,
                                     @Param("status") AttendanceStatus status);
}