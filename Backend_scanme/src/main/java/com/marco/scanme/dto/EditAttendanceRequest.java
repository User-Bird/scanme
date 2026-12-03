package com.marco.scanme.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record EditAttendanceRequest(
        @NotNull Long assignmentId,
        @NotNull Long slotId,
        @NotNull LocalDate date,
        @NotEmpty @Valid List<CellChange> changes) {}