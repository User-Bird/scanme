package com.marco.scanme.dto;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record SlotRequest(
        @NotNull DayOfWeek dayOfWeek,      // java.time.DayOfWeek
        @NotNull LocalTime startTime,      // java.time.LocalTime
        @NotNull LocalTime endTime) {}