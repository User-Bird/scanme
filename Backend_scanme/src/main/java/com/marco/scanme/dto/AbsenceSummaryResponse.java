package com.marco.scanme.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AbsenceSummaryResponse(double totalAbsentHours, List<ModuleAbsence> modules) {

    public record ModuleAbsence(Long moduleId, String moduleName, double absentHours,
                                int absentPeriods, List<AbsentPeriod> periods) {}

    public record AbsentPeriod(LocalDate date, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {}
}