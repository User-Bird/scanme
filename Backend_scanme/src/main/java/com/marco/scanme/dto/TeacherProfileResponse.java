package com.marco.scanme.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public record TeacherProfileResponse(
        Long id, String firstName, String lastName, String email, String phone,
        List<AssignmentView> assignments) {

    public record AssignmentView(
            Long id, Long moduleId, String moduleName,
            Long groupNameId, String groupType, String specialty, int studyYear, int semester,
            List<SlotView> slots) {}

    public record SlotView(Long id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {}
}