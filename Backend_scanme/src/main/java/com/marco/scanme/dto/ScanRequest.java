package com.marco.scanme.dto;

import jakarta.validation.constraints.NotBlank;

public record ScanRequest(@NotBlank String token) {}