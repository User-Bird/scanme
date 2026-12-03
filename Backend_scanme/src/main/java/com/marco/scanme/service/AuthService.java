package com.marco.scanme.service;

import com.marco.scanme.dto.AuthResponse;
import com.marco.scanme.dto.LoginRequest;
import com.marco.scanme.dto.RegisterStudentRequest;
import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.Student;
import com.marco.scanme.repository.GroupNameRepository;
import com.marco.scanme.repository.StudentRepository;
import com.marco.scanme.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final StudentRepository studentRepo;
    private final GroupNameRepository groupRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthResponse registerStudent(RegisterStudentRequest r) {
        if (studentRepo.existsByEmail(r.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        if (studentRepo.existsByMassarCode(r.massarCode()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Massar code already used");

        GroupName group = groupRepo.findById(r.groupNameId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group not found"));

        Student s = new Student();
        s.setFirstName(r.firstName());
        s.setLastName(r.lastName());
        s.setEmail(r.email());
        s.setPassword(encoder.encode(r.password()));
        s.setMassarCode(r.massarCode());
        s.setAge(r.age());
        s.setGroupName(group);
        studentRepo.save(s);

        return new AuthResponse(jwt.generateToken(s.getId(), s.getEmail(), "STUDENT"), "STUDENT", s.getId());
    }

    public AuthResponse loginStudent(LoginRequest r) {
        Student s = studentRepo.findByEmail(r.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        if (!encoder.matches(r.password(), s.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        return new AuthResponse(jwt.generateToken(s.getId(), s.getEmail(), "STUDENT"), "STUDENT", s.getId());
    }
}