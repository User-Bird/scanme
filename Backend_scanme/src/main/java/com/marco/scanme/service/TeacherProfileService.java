package com.marco.scanme.service;

import com.marco.scanme.dto.ChangePasswordRequest;
import com.marco.scanme.dto.TeacherProfileResponse;
import com.marco.scanme.dto.UpdateTeacherRequest;
import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.ScheduleSlot;
import com.marco.scanme.entity.Teacher;
import com.marco.scanme.repository.ScheduleSlotRepository;
import com.marco.scanme.repository.TeacherRepository;
import com.marco.scanme.repository.TeachingAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherProfileService {
    private final TeacherRepository teacherRepo;
    private final TeachingAssignmentRepository assignmentRepo;
    private final ScheduleSlotRepository slotRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public TeacherProfileResponse get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public TeacherProfileResponse update(Long id, UpdateTeacherRequest r) {
        Teacher t = find(id);
        if (!t.getEmail().equals(r.email()) && teacherRepo.existsByEmail(r.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        t.setFirstName(r.firstName());
        t.setLastName(r.lastName());
        t.setEmail(r.email());
        t.setPhone(r.phone());
        return toDto(t);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest r) {
        Teacher t = find(id);
        if (!encoder.matches(r.currentPassword(), t.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
        t.setPassword(encoder.encode(r.newPassword()));
    }

    private Teacher find(Long id) {
        return teacherRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found"));
    }

    private TeacherProfileResponse toDto(Teacher t) {
        List<TeacherProfileResponse.AssignmentView> assignments =
                assignmentRepo.findByTeacherId(t.getId()).stream().map(a -> {
                    List<TeacherProfileResponse.SlotView> slots =
                            slotRepo.findByAssignmentId(a.getId()).stream()
                                    .sorted(Comparator.comparing(ScheduleSlot::getDayOfWeek)
                                            .thenComparing(ScheduleSlot::getStartTime))
                                    .map(s -> new TeacherProfileResponse.SlotView(
                                            s.getId(), s.getDayOfWeek(), s.getStartTime(), s.getEndTime()))
                                    .toList();
                    GroupName g = a.getGroupName();
                    return new TeacherProfileResponse.AssignmentView(
                            a.getId(), a.getModule().getId(), a.getModule().getName(),
                            g.getId(), g.getType().name(), g.getSpecialty(), g.getStudyYear(), g.getSemester(), slots);
                }).toList();
        return new TeacherProfileResponse(t.getId(), t.getFirstName(), t.getLastName(),
                t.getEmail(), t.getPhone(), assignments);
    }
}