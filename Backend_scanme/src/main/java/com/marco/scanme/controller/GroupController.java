package com.marco.scanme.controller;

import com.marco.scanme.entity.GroupName;
import com.marco.scanme.repository.GroupNameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GroupController {
    private final GroupNameRepository groupRepo;

    @GetMapping("/api/groups")
    public List<GroupName> all() {
        return groupRepo.findAll();
    }
}