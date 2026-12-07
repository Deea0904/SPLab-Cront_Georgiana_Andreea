package com.example.proj.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateCaseRequest(
        @NotBlank String patientDescription,
        @Min(1) @Max(5) int expectedLevel,
        String llmOutput,
        @Min(1) @Max(5) int llmLevel,
        @Min(0) @Max(10) int score) {
}