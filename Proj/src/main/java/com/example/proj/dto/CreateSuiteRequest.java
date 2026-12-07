package com.example.proj.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSuiteRequest(@NotBlank String name, String description) {
}