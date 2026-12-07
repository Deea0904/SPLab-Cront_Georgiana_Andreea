package com.example.proj.dto;

import com.example.proj.model.TestSuite;

public record SuiteResponse(Long id, String name, String description) {

    public static SuiteResponse from(TestSuite suite) {
        return new SuiteResponse(suite.getId(), suite.getName(), suite.getDescription());
    }
}