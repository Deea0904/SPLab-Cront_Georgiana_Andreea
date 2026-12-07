package com.example.proj.command;

import com.example.proj.exception.NotFoundException;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestSuite;
import com.example.proj.repository.ScenarioRepository;
import com.example.proj.repository.TestSuiteRepository;

public class AddScenarioCommand implements Command<Scenario> {

    private final TestSuiteRepository suiteRepository;
    private final ScenarioRepository scenarioRepository;
    private final Long suiteId;
    private final String name;

    public AddScenarioCommand(TestSuiteRepository suiteRepository,
                              ScenarioRepository scenarioRepository,
                              Long suiteId, String name) {
        this.suiteRepository = suiteRepository;
        this.scenarioRepository = scenarioRepository;
        this.suiteId = suiteId;
        this.name = name;
    }

    @Override
    public Scenario execute() {
        TestSuite suite = suiteRepository.findById(suiteId)
                .orElseThrow(() -> new NotFoundException("Suite " + suiteId + " not found"));
        Scenario scenario = new Scenario(name);
        suite.addScenario(scenario);
        return scenarioRepository.save(scenario);
    }
}