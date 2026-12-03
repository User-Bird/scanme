package com.marco.scanme.dto;

import jakarta.validation.constraints.*;

public record RegisterStudentRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String massarCode,
        @Min(15) Integer age,
        @NotNull Long groupNameId) {}