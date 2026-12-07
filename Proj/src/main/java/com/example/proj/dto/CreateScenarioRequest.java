package com.example.proj.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateScenarioRequest(@NotBlank String name) {
}