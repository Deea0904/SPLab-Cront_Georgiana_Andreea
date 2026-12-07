package com.example.proj.command;

import com.example.proj.model.TestSuite;
import com.example.proj.repository.TestSuiteRepository;

public class AddSuiteCommand implements Command<TestSuite> {

    private final TestSuiteRepository suiteRepository;
    private final String name;
    private final String description;

    public AddSuiteCommand(TestSuiteRepository suiteRepository, String name, String description) {
        this.suiteRepository = suiteRepository;
        this.name = name;
        this.description = description;
    }

    @Override
    public TestSuite execute() {
        return suiteRepository.save(new TestSuite(name, description));
    }
}