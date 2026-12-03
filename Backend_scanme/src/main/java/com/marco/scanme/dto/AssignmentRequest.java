package com.marco.scanme.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AssignmentRequest(
        @NotNull Long moduleId,
        @NotNull Long groupNameId,
        @NotEmpty @Valid List<SlotRequest> slots) {}