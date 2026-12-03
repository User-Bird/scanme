package com.marco.scanme.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AssignmentRequest(
        @NotNull Long moduleId,
        @NotNull Long groupNameId,
        @NotNull @Size(min = 2, message = "Each subject needs at least 2 weekly periods")
        @Valid List<SlotRequest> slots) {}