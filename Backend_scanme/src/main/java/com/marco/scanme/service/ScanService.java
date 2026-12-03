package com.marco.scanme.service;


import com.marco.scanme.entity.*;
import com.marco.scanme.repository.AttendanceRepository;
import com.marco.scanme.repository.AttendanceSessionRepository;
import com.marco.scanme.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.marco.scanme.dto.ScanResponse;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ScanService {
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRepository attendanceRepo;
    private final StudentRepository studentRepo;
    private final QrSessionService qrService;
    private final Clock clock;

    @Transactional
    public ScanResponse scan(Long studentId, String token) {
        LocalDateTime now = LocalDateTime.now(clock);

        AttendanceSession session = sessionRepo.findByTokenForUpdate(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid code, scan again"));

        ScheduleSlot slot = session.getSlot();
        LocalDateTime start = LocalDateTime.of(session.getSessionDate(), slot.getStartTime());
        LocalDateTime end = LocalDateTime.of(session.getSessionDate(), slot.getEndTime());
        if (session.getStatus() != SessionStatus.ACTIVE || now.isBefore(start) || !now.isBefore(end))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This code has expired");

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        if (!student.getGroupName().getId().equals(slot.getAssignment().getGroupName().getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This lesson is not for your group");

        Attendance a = attendanceRepo.findByStudentIdAndSessionId(studentId, session.getId()).orElse(null);
        if (a != null && a.getStatus() == AttendanceStatus.PRESENT)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already marked present");
        if (a == null) {
            a = new Attendance();
            a.setStudent(student);
            a.setSession(session);
        }
        a.setStatus(AttendanceStatus.PRESENT);
        a.setMethod(AttendanceMethod.SCAN);
        a.setRecordedAt(now);
        attendanceRepo.save(a);

        session.setCurrentToken(qrService.newToken());   // the old code is dead from now on

        return new ScanResponse("Marked present", slot.getAssignment().getModule().getName(),
                slot.getStartTime(), slot.getEndTime());
    }
}