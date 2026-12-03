package com.marco.scanme.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_names",
        uniqueConstraints = @UniqueConstraint(columnNames = {"type", "specialty", "semester"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GroupName {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GroupType type;

    @Column(nullable = false)
    private String specialty;

    @Column(nullable = false)
    private int studyYear;      // 1-3 licence, 1-2 master

    @Column(nullable = false)
    private int semester;       // 1-6 licence, 1-4 master
}