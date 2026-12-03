package com.marco.scanme.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_names",
        uniqueConstraints = @UniqueConstraint(columnNames = {"type", "specialty", "studyYear"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GroupName {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GroupType type;

    @Column(nullable = false)
    private String specialty;   // "Math", "IT", "Software Engineering"...

    @Column(nullable = false)
    private int studyYear;      // 1-3 for licence, 1-2 for master
}