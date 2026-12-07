package com.example.proj.dto;

import com.example.proj.model.Scenario;

public record ScenarioResponse(Long id, String name) {

    public static ScenarioResponse from(Scenario scenario) {
        return new ScenarioResponse(scenario.getId(), scenario.getName());
    }
}