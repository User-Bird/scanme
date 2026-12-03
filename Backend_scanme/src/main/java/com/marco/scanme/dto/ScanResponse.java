package com.marco.scanme.dto;

import java.time.LocalTime;

public record ScanResponse(String message, String moduleName, LocalTime startTime, LocalTime endTime) {}