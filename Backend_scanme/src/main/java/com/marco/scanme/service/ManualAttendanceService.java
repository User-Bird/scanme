package com.marco.scanme.service;

import com.marco.scanme.dto.CellChange;
import com.marco.scanme.dto.CellStatus;
import com.marco.scanme.dto.EditAttendanceRequest;
import com.marco.scanme.entity.*;
import com.marco.scanme.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ManualAttendanceService {
    private final TeachingAssignmentRepository assignmentRepo;
    private final ScheduleSlotRepository slotRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRepository attendanceRepo;
    private final StudentRepository studentRepo;
    private final Clock clock;

    @Transactional
    public int edit(Long teacherId, EditAttendanceRequest r) {
        TeachingAssignment a = assignmentRepo.findById(r.assignmentId())
                .filter(x -> x.getTeacher().getId().equals(teacherId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found"));
        ScheduleSlot slot = slotRepo.findById(r.slotId())
                .filter(s -> s.getAssignment().getId().equals(a.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Period not found"));

        if (r.date().getDayOfWeek() != slot.getDayOfWeek())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "That period is on " + slot.getDayOfWeek() + ", not on " + r.date());
        LocalDateTime now = LocalDateTime.now(clock);
        if (LocalDateTime.of(r.date(), slot.getStartTime()).isAfter(now))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This period has not started yet");

        AttendanceSession session = sessionRepo.findBySlotIdAndSessionDate(slot.getId(), r.date())
                .orElseGet(() -> {
                    AttendanceSession s = new AttendanceSession();   // starts as IDLE
                    s.setSlot(slot);
                    s.setSessionDate(r.date());
                    return sessionRepo.save(s);
                });

        Long groupId = a.getGroupName().getId();
        for (CellChange c : r.changes()) {
            Student st = studentRepo.findById(c.studentId())
                    .filter(s -> s.getGroupName().getId().equals(groupId))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Student " + c.studentId() + " is not in this group"));
            Optional<Attendance> existing = attendanceRepo.findByStudentIdAndSessionId(st.getId(), session.getId());

            if (c.status() == CellStatus.EMPTY) {
                existing.ifPresent(attendanceRepo::delete);
            } else {
                Attendance at = existing.orElseGet(() -> {
                    Attendance n = new Attendance();
                    n.setStudent(st);
                    n.setSession(session);
                    return n;
                });
                at.setStatus(c.status() == CellStatus.PRESENT ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT);
                at.setMethod(AttendanceMethod.MANUAL);
                at.setRecordedAt(now);
                attendanceRepo.save(at);
            }
        }
        return r.changes().size();
    }
}