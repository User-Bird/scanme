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

    static final String IA_EDU = "Intelligence Artificielle, Analyse de Données et Technologies Émergentes pour l'Éducation et la Formation";
    static final String GAMING = "Ingénierie & Analytique des Données appliquées à l'Industrie du Gaming";

    @Override
    public void run(String... args) {
        // Groups: (type, specialty, semester). Add S2, S3, S4 lines here when you have them.
        group(GroupType.MASTER, IA_EDU, 1);
        group(GroupType.MASTER, GAMING, 1);

        // Modules (names must match the teacher script exactly)
        for (String name : List.of(
                "Compétences professionnelles",
                "Programmation Python et Jeux éducatifs",
                "Didactique générale et professionnelle",
                "Ingénierie de la formation",
                "Psychologie et Apprentissage",
                "Mathématiques appliquées au Machine Learning",
                "Langue étrangère (B)",
                "Bases de données et Big Data",
                "Compétences Numériques et Transformation Digitale",
                "Fondamentaux de l'Intelligence Artificielle",
                "Langue étrangère : Anglais",
                "Mathématiques Appliquées aux Sciences de l'Ingénieur",
                "Programmation Orientée Objet et Architectures Logicielles",
                "Introduction aux Systèmes Multi Agents")) {
            module(name);
        }
    }

    private void group(GroupType type, String specialty, int semester) {
        if (!groupRepo.existsByTypeAndSpecialtyAndSemester(type, specialty, semester)) {
            groupRepo.save(new GroupName(null, type, specialty, (semester + 1) / 2, semester));
        }
    }

    private void module(String name) {
        if (!moduleRepo.existsByName(name)) {
            moduleRepo.save(new Module(null, name));
        }
    }
}