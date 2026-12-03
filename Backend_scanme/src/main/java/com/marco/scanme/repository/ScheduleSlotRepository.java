package com.marco.scanme.repository;

import com.marco.scanme.entity.ScheduleSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScheduleSlotRepository extends JpaRepository<ScheduleSlot, Long> {
    List<ScheduleSlot> findByAssignmentId(Long assignmentId);
}