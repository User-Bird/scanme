package com.marco.scanme.service;

import com.marco.scanme.dto.SessionStateResponse;
import com.marco.scanme.entity.*;
import com.marco.scanme.repository.AttendanceRepository;
import com.marco.scanme.repository.AttendanceSessionRepository;
import com.marco.scanme.repository.ScheduleSlotRepository;
import com.marco.scanme.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QrSessionService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ScheduleSlotRepository slotRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRepository attendanceRepo;
    private final StudentRepository studentRepo;
    private final Clock clock;

    /** Teacher clicks Generate. */
    @Transactional
    public SessionStateResponse generate(Long teacherId) {
        LocalDateTime now = LocalDateTime.now(clock);
        ScheduleSlot slot = runningSlot(teacherId, now)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "No lesson of yours is running right now"));

        AttendanceSession session = sessionRepo
                .findBySlotIdAndSessionDate(slot.getId(), now.toLocalDate())
                .orElseGet(() -> {
                    AttendanceSession s = new AttendanceSession();
                    s.setSlot(slot);
                    s.setSessionDate(now.toLocalDate());
                    return s;
                });

        // Already active: just return the current token (a page refresh must not break anything)
        if (session.getStatus() != SessionStatus.ACTIVE) {
            session.setStatus(SessionStatus.ACTIVE);
            session.setCurrentToken(newToken());
            session = sessionRepo.save(session);
            createAbsentRows(session, slot);
        }
        return toState(slot, session, now);
    }

    /** The teacher's screen polls this every second or two. */
    @Transactional(readOnly = true)
    public SessionStateResponse current(Long teacherId) {
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<ScheduleSlot> slot = runningSlot(teacherId, now);
        if (slot.isEmpty()) return SessionStateResponse.noLesson();
        AttendanceSession session = sessionRepo
                .findBySlotIdAndSessionDate(slot.get().getId(), now.toLocalDate())
                .orElse(null);
        return toState(slot.get(), session, now);
    }

    /** Every minute: sessions whose period ended become EXPIRED and lose their token. */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void expireOld() {
        LocalDateTime now = LocalDateTime.now(clock);
        for (AttendanceSession s : sessionRepo.findByStatus(SessionStatus.ACTIVE)) {
            LocalDateTime end = LocalDateTime.of(s.getSessionDate(), s.getSlot().getEndTime());
            if (!now.isBefore(end)) {
                s.setStatus(SessionStatus.EXPIRED);
                s.setCurrentToken(null);
            }
        }
    }

    // ---------- helpers ----------

    private Optional<ScheduleSlot> runningSlot(Long teacherId, LocalDateTime now) {
        LocalTime t = now.toLocalTime();
        return slotRepo.findByAssignmentTeacherIdAndDayOfWeek(teacherId, now.getDayOfWeek())
                .stream()
                .filter(s -> !t.isBefore(s.getStartTime()) && t.isBefore(s.getEndTime()))
                .findFirst();
    }

    private void createAbsentRows(AttendanceSession session, ScheduleSlot slot) {
        Set<Long> already = attendanceRepo.findBySessionId(session.getId()).stream()
                .map(a -> a.getStudent().getId())
                .collect(Collectors.toSet());
        List<Attendance> rows = new ArrayList<>();
        for (Student st : studentRepo.findByGroupNameId(slot.getAssignment().getGroupName().getId())) {
            if (already.contains(st.getId())) continue;
            Attendance a = new Attendance();
            a.setStudent(st);
            a.setSession(session);
            a.setStatus(AttendanceStatus.ABSENT);
            rows.add(a);
        }
        attendanceRepo.saveAll(rows);
    }

    private String newToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private SessionStateResponse toState(ScheduleSlot slot, AttendanceSession session, LocalDateTime now) {
        GroupName g = slot.getAssignment().getGroupName();
        String groupLabel = g.getType() + " " + g.getSpecialty() + " - year " + g.getStudyYear();
        Instant expiresAt = LocalDateTime.of(now.toLocalDate(), slot.getEndTime())
                .atZone(clock.getZone()).toInstant();
        boolean has = session != null;
        return new SessionStateResponse(
                true,
                has ? session.getId() : null,
                has ? session.getStatus() : SessionStatus.IDLE,
                has ? session.getCurrentToken() : null,
                slot.getAssignment().getModule().getName(),
                groupLabel,
                slot.getStartTime(),
                slot.getEndTime(),
                expiresAt,
                has ? attendanceRepo.countBySessionIdAndStatus(session.getId(), AttendanceStatus.PRESENT) : 0,
                studentRepo.countByGroupNameId(g.getId()));
    }
}