package com.marco.scanme.service;

import com.marco.scanme.dto.AbsenceSummaryResponse;
import com.marco.scanme.entity.Attendance;
import com.marco.scanme.entity.AttendanceStatus;
import com.marco.scanme.entity.Student;
import com.marco.scanme.entity.TeachingAssignment;
import com.marco.scanme.repository.AttendanceRepository;
import com.marco.scanme.repository.StudentRepository;
import com.marco.scanme.repository.TeachingAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AbsenceService {
    private final StudentRepository studentRepo;
    private final TeachingAssignmentRepository assignmentRepo;
    private final AttendanceRepository attendanceRepo;

    @Transactional(readOnly = true)
    public AbsenceSummaryResponse forStudent(Long studentId) {
        Student st = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        // every module the student's group has, so modules with 0 absences still show up
        Map<Long, String> names = new LinkedHashMap<>();
        for (TeachingAssignment ta : assignmentRepo.findByGroupNameId(st.getGroupName().getId()))
            names.putIfAbsent(ta.getModule().getId(), ta.getModule().getName());

        Map<Long, List<Attendance>> byModule = new HashMap<>();
        for (Attendance at : attendanceRepo.findWithDetails(studentId, AttendanceStatus.ABSENT)) {
            var m = at.getSession().getSlot().getAssignment().getModule();
            names.putIfAbsent(m.getId(), m.getName());
            byModule.computeIfAbsent(m.getId(), k -> new ArrayList<>()).add(at);
        }

        List<AbsenceSummaryResponse.ModuleAbsence> modules = new ArrayList<>();
        double total = 0;
        for (var e : names.entrySet()) {
            List<AbsenceSummaryResponse.AbsentPeriod> periods =
                    byModule.getOrDefault(e.getKey(), List.of()).stream()
                            .map(at -> new AbsenceSummaryResponse.AbsentPeriod(
                                    at.getSession().getSessionDate(),
                                    at.getSession().getSlot().getDayOfWeek(),
                                    at.getSession().getSlot().getStartTime(),
                                    at.getSession().getSlot().getEndTime()))
                            .sorted(Comparator.comparing(AbsenceSummaryResponse.AbsentPeriod::date)
                                    .thenComparing(AbsenceSummaryResponse.AbsentPeriod::startTime))
                            .toList();
            long minutes = periods.stream()
                    .mapToLong(p -> Duration.between(p.startTime(), p.endTime()).toMinutes()).sum();
            double hours = minutes / 60.0;
            total += hours;
            modules.add(new AbsenceSummaryResponse.ModuleAbsence(
                    e.getKey(), e.getValue(), hours, periods.size(), periods));
        }
        modules.sort(Comparator.comparing(AbsenceSummaryResponse.ModuleAbsence::moduleName));
        return new AbsenceSummaryResponse(total, modules);
    }
}