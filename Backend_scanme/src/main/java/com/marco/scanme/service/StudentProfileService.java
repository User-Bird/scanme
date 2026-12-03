package com.marco.scanme.service;

import com.marco.scanme.dto.ChangePasswordRequest;
import com.marco.scanme.dto.StudentProfileResponse;
import com.marco.scanme.dto.UpdateStudentRequest;
import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.Student;
import com.marco.scanme.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StudentProfileService {
    private final StudentRepository studentRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public StudentProfileResponse get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public StudentProfileResponse update(Long id, UpdateStudentRequest r) {
        Student s = find(id);
        if (!s.getEmail().equals(r.email()) && studentRepo.existsByEmail(r.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        if (!s.getMassarCode().equals(r.massarCode()) && studentRepo.existsByMassarCode(r.massarCode()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Massar code already used");

        s.setFirstName(r.firstName());
        s.setLastName(r.lastName());
        s.setEmail(r.email());
        s.setMassarCode(r.massarCode());
        s.setAge(r.age());
        return toDto(s);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest r) {
        Student s = find(id);
        if (!encoder.matches(r.currentPassword(), s.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
        s.setPassword(encoder.encode(r.newPassword()));
    }

    private Student find(Long id) {
        return studentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    private StudentProfileResponse toDto(Student s) {
        GroupName g = s.getGroupName();
        return new StudentProfileResponse(s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(),
                s.getMassarCode(), s.getAge(),
                g.getId(), g.getType().name(), g.getSpecialty(), g.getStudyYear(), g.getSemester());
    }
}