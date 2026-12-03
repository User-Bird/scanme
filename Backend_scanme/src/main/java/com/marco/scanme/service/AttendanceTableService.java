package com.marco.scanme.service;

import com.marco.scanme.dto.AttendanceTableResponse;
import com.marco.scanme.entity.*;
import com.marco.scanme.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceTableService {
    private final TeachingAssignmentRepository assignmentRepo;
    private final ScheduleSlotRepository slotRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRepository attendanceRepo;
    private final StudentRepository studentRepo;
    private final Clock clock;

    @Transactional(readOnly = true)
    public AttendanceTableResponse table(Long teacherId, Long assignmentId, LocalDate from, LocalDate to) {
        TeachingAssignment a = assignmentRepo.findById(assignmentId)
                .filter(x -> x.getTeacher().getId().equals(teacherId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found"));

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        LocalDate end = (to == null || to.isAfter(today)) ? today : to;
        LocalDate start = (from == null) ? end.minusWeeks(8) : from;
        if (start.isAfter(end))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be before 'to'");
        if (ChronoUnit.DAYS.between(start, end) > 366)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Range too long (max one year)");

        // Columns: every period of this assignment that has started, whether or not the QR was used
        List<ScheduleSlot> slots = slotRepo.findByAssignmentId(assignmentId);
        List<AttendanceTableResponse.PeriodColumn> periods = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            for (ScheduleSlot s : slots) {
                if (s.getDayOfWeek() == d.getDayOfWeek()
                        && !LocalDateTime.of(d, s.getStartTime()).isAfter(now)) {
                    periods.add(new AttendanceTableResponse.PeriodColumn(
                            s.getId(), d, d.getDayOfWeek(), s.getStartTime(), s.getEndTime()));
                }
            }
        }
        periods.sort(Comparator.comparing(AttendanceTableResponse.PeriodColumn::date)
                .thenComparing(AttendanceTableResponse.PeriodColumn::startTime));

        List<Student> students = studentRepo.findByGroupNameId(a.getGroupName().getId()).stream()
                .sorted(Comparator.comparing(Student::getLastName).thenComparing(Student::getFirstName))
                .toList();

        Map<String, Long> sessionIds = new HashMap<>();                 // "slotId|date" -> sessionId
        Map<Long, Map<Long, AttendanceStatus>> marks = new HashMap<>(); // sessionId -> studentId -> status
        if (!periods.isEmpty()) {
            List<Long> slotIds = slots.stream().map(ScheduleSlot::getId).toList();
            List<AttendanceSession> sessions =
                    sessionRepo.findBySlotIdInAndSessionDateBetween(slotIds, start, end);
            for (AttendanceSession s : sessions)
                sessionIds.put(s.getSlot().getId() + "|" + s.getSessionDate(), s.getId());
            if (!sessions.isEmpty()) {
                List<Long> ids = sessions.stream().map(AttendanceSession::getId).toList();
                for (Attendance at : attendanceRepo.findBySessionIdIn(ids))
                    marks.computeIfAbsent(at.getSession().getId(), k -> new HashMap<>())
                            .put(at.getStudent().getId(), at.getStatus());
            }
        }

        List<AttendanceTableResponse.StudentRow> rows = new ArrayList<>();
        for (Student st : students) {
            List<Integer> cells = new ArrayList<>();
            for (AttendanceTableResponse.PeriodColumn p : periods) {
                Long sid = sessionIds.get(p.slotId() + "|" + p.date());
                AttendanceStatus status = sid == null ? null : marks.getOrDefault(sid, Map.of()).get(st.getId());
                cells.add(status == null ? -1 : (status == AttendanceStatus.PRESENT ? 1 : 0));
            }
            rows.add(new AttendanceTableResponse.StudentRow(
                    st.getId(), st.getFirstName(), st.getLastName(), st.getMassarCode(), cells));
        }

        GroupName g = a.getGroupName();
        String label = g.getType() + " " + g.getSpecialty() + " - year " + g.getStudyYear();
        return new AttendanceTableResponse(a.getId(), a.getModule().getName(), label, periods, rows);
    }
}