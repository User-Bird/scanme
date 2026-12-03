package com.marco.scanme.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeRequest(@NotBlank String code) {}