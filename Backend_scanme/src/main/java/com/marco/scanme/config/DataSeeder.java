package com.marco.scanme.config;

import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.GroupType;
import com.marco.scanme.entity.Module;
import com.marco.scanme.repository.GroupNameRepository;
import com.marco.scanme.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final GroupNameRepository groupRepo;
    private final ModuleRepository moduleRepo;

    @Override
    public void run(String... args) {
        if (groupRepo.count() == 0) {
            // Licence: 3 years
            for (String spec : List.of("Math", "IT")) {
                for (int y = 1; y <= 3; y++) {
                    groupRepo.save(new GroupName(null, GroupType.LICENCE, spec, y));
                }
            }
            // Master: 2 years
            for (String spec : List.of("Software Engineering", "Data Science")) {
                for (int y = 1; y <= 2; y++) {
                    groupRepo.save(new GroupName(null, GroupType.MASTER, spec, y));
                }
            }
        }
        if (moduleRepo.count() == 0) {
            for (String name : List.of("English", "Math", "Java", "Databases",
                    "Algorithms", "Networks", "Statistics")) {
                moduleRepo.save(new Module(null, name));
            }
        }
    }
}