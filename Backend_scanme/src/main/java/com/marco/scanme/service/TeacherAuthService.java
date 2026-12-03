package com.marco.scanme.service;

import com.marco.scanme.dto.*;
import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.ScheduleSlot;
import com.marco.scanme.entity.Teacher;
import com.marco.scanme.entity.TeachingAssignment;
import com.marco.scanme.entity.Module;
import com.marco.scanme.repository.*;
import com.marco.scanme.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TeacherAuthService {
    private final TeacherRepository teacherRepo;
    private final ModuleRepository moduleRepo;
    private final GroupNameRepository groupRepo;
    private final TeachingAssignmentRepository assignmentRepo;
    private final ScheduleSlotRepository slotRepo;
    private final TeacherCodeService codeService;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Transactional
    public AuthResponse register(RegisterTeacherRequest r, String ip) {
        codeService.check(ip, r.accessCode());
        if (teacherRepo.existsByEmail(r.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        validateSchedule(r);

        Teacher t = new Teacher();
        t.setFirstName(r.firstName());
        t.setLastName(r.lastName());
        t.setEmail(r.email());
        t.setPassword(encoder.encode(r.password()));
        t.setPhone(r.phone());
        teacherRepo.save(t);

        for (AssignmentRequest a : r.assignments()) {
            Module m = moduleRepo.findById(a.moduleId())
                    .orElseThrow(() -> bad("Module not found"));
            GroupName g = groupRepo.findById(a.groupNameId())
                    .orElseThrow(() -> bad("Group not found"));
            TeachingAssignment ta = assignmentRepo.save(new TeachingAssignment(null, t, m, g));
            for (SlotRequest s : a.slots())
                slotRepo.save(new ScheduleSlot(null, ta, s.dayOfWeek(), s.startTime(), s.endTime()));
        }
        return new AuthResponse(jwt.generateToken(t.getId(), t.getEmail(), "TEACHER"), "TEACHER", t.getId());
    }

    public AuthResponse login(LoginRequest r) {
        Teacher t = teacherRepo.findByEmail(r.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        if (!encoder.matches(r.password(), t.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        return new AuthResponse(jwt.generateToken(t.getId(), t.getEmail(), "TEACHER"), "TEACHER", t.getId());
    }

    private void validateSchedule(RegisterTeacherRequest r) {
        Set<String> pairs = new HashSet<>();
        List<SlotRequest> all = new ArrayList<>();
        for (AssignmentRequest a : r.assignments()) {
            if (!pairs.add(a.moduleId() + "-" + a.groupNameId()))
                throw bad("Same module and group listed twice");
            for (SlotRequest s : a.slots()) {
                if (!s.endTime().isAfter(s.startTime())
                        || Duration.between(s.startTime(), s.endTime()).toMinutes() > 240)
                    throw bad("A period must end after it starts and last at most 4 hours");
                all.add(s);
            }
        }
        for (int i = 0; i < all.size(); i++)
            for (int j = i + 1; j < all.size(); j++) {
                SlotRequest x = all.get(i), y = all.get(j);
                if (x.dayOfWeek() == y.dayOfWeek()
                        && x.startTime().isBefore(y.endTime())
                        && y.startTime().isBefore(x.endTime()))
                    throw bad("Two of your periods overlap");
            }
    }

    private ResponseStatusException bad(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }
}