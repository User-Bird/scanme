package com.marco.scanme.dto;

public record AuthResponse(String token, String role, Long id) {}