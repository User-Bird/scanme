package com.marco.scanme.repository;

import com.marco.scanme.entity.AttendanceSession;
import com.marco.scanme.entity.SessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySlotIdAndSessionDate(Long slotId, LocalDate date);
    Optional<AttendanceSession> findByCurrentToken(String token);
    List<AttendanceSession> findByStatus(SessionStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AttendanceSession s where s.currentToken = :token")
    Optional<AttendanceSession> findByTokenForUpdate(@Param("token") String token);
    List<AttendanceSession> findBySlotIdInAndSessionDateBetween(Collection<Long> slotIds, LocalDate from, LocalDate to);
}