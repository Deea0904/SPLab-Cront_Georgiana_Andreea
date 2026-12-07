package com.example.proj.command;

import com.example.proj.dto.CreateCaseRequest;
import com.example.proj.exception.NotFoundException;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.repository.ScenarioRepository;
import com.example.proj.repository.TestCaseRepository;

public class AddCaseCommand implements Command<TestCase> {

    private final ScenarioRepository scenarioRepository;
    private final TestCaseRepository caseRepository;
    private final Long scenarioId;
    private final CreateCaseRequest request;

    public AddCaseCommand(ScenarioRepository scenarioRepository,
                          TestCaseRepository caseRepository,
                          Long scenarioId, CreateCaseRequest request) {
        this.scenarioRepository = scenarioRepository;
        this.caseRepository = caseRepository;
        this.scenarioId = scenarioId;
        this.request = request;
    }

    @Override
    public TestCase execute() {
        Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new NotFoundException("Scenario " + scenarioId + " not found"));
        TestCase testCase = new TestCase(request.patientDescription(), request.expectedLevel(),
                request.llmOutput(), request.llmLevel(), request.score());
        scenario.addCase(testCase);
        return caseRepository.save(testCase);
    }
}