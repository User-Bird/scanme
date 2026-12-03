package com.marco.scanme.dto;

public record StudentProfileResponse(
        Long id, String firstName, String lastName, String email,
        String massarCode, Integer age,
        Long groupNameId, String groupType, String specialty, int studyYear,int semester) {}
