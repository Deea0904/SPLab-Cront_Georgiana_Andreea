package com.example.proj.dto;

import com.example.proj.model.TestCase;

public record CaseResponse(Long id, String patientDescription, int expectedLevel,
                           String llmOutput, int llmLevel, int score, boolean correct) {

    public static CaseResponse from(TestCase c) {
        return new CaseResponse(c.getId(), c.getPatientDescription(), c.getExpectedLevel(),
                c.getLlmOutput(), c.getLlmLevel(), c.getScore(), c.isCorrect());
    }
}