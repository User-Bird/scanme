package com.marco.scanme.repository;

import com.marco.scanme.entity.GroupName;
import com.marco.scanme.entity.GroupType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupNameRepository extends JpaRepository<GroupName, Long> {
    boolean existsByTypeAndSpecialtyAndSemester(GroupType type, String specialty, int semester);
}