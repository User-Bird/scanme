package com.marco.scanme.dto;

import jakarta.validation.constraints.NotNull;

public record CellChange(@NotNull Long studentId, @NotNull CellStatus status) {}