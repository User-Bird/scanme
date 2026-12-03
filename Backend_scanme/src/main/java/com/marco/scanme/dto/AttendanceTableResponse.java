package com.marco.scanme.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AttendanceTableResponse(
        Long assignmentId, String moduleName, String groupName,
        List<PeriodColumn> periods, List<StudentRow> students) {

    public record PeriodColumn(Long slotId, LocalDate date, DayOfWeek dayOfWeek,
                               LocalTime startTime, LocalTime endTime) {}

    /** cells line up with periods: 1 = present, 0 = absent, -1 = empty */
    public record StudentRow(Long studentId, String firstName, String lastName,
                             String massarCode, List<Integer> cells) {}
}