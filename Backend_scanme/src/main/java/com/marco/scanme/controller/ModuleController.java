package com.marco.scanme.controller;

import com.marco.scanme.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.marco.scanme.entity.Module;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ModuleController {
    private final ModuleRepository moduleRepo;

    @GetMapping("/api/modules")
    public List<Module> all() { return moduleRepo.findAll(); }
}