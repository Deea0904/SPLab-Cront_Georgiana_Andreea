package com.example.proj.service;

import com.example.proj.command.AddCaseCommand;
import com.example.proj.command.AddScenarioCommand;
import com.example.proj.command.AddSuiteCommand;
import com.example.proj.command.CommandExecutor;
import com.example.proj.dto.*;
import com.example.proj.exception.NotFoundException;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.model.TestSuite;
import com.example.proj.repository.ScenarioRepository;
import com.example.proj.repository.TestCaseRepository;
import com.example.proj.repository.TestSuiteRepository;
import org.springframework.stereotype.Service;
import com.example.proj.visitor.TreeBuilderVisitor;
import org.springframework.transaction.annotation.Transactional;
import com.example.proj.visitor.SummaryVisitor;

import java.util.List;

@Service
public class TestTreeService {

    private final CommandExecutor executor;
    private final TestSuiteRepository suiteRepository;
    private final ScenarioRepository scenarioRepository;
    private final TestCaseRepository caseRepository;

    public TestTreeService(CommandExecutor executor,
                           TestSuiteRepository suiteRepository,
                           ScenarioRepository scenarioRepository,
                           TestCaseRepository caseRepository) {
        this.executor = executor;
        this.suiteRepository = suiteRepository;
        this.scenarioRepository = scenarioRepository;
        this.caseRepository = caseRepository;
    }

    public SuiteResponse addSuite(CreateSuiteRequest request) {
        TestSuite suite = executor.run(
                new AddSuiteCommand(suiteRepository, request.name(), request.description()));
        return SuiteResponse.from(suite);
    }

    public List<SuiteResponse> listSuites() {
        return suiteRepository.findAll().stream().map(SuiteResponse::from).toList();
    }

    public ScenarioResponse addScenario(Long suiteId, CreateScenarioRequest request) {
        Scenario scenario = executor.run(
                new AddScenarioCommand(suiteRepository, scenarioRepository, suiteId, request.name()));
        return ScenarioResponse.from(scenario);
    }

    public CaseResponse addCase(Long scenarioId, CreateCaseRequest request) {
        TestCase testCase = executor.run(
                new AddCaseCommand(scenarioRepository, caseRepository, scenarioId, request));
        return CaseResponse.from(testCase);
    }

    public CaseResponse getCase(Long id) {
        return caseRepository.findById(id)
                .map(CaseResponse::from)
                .orElseThrow(() -> new NotFoundException("Test case " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public TreeNodeResponse getSuiteTree(Long suiteId) {
        TestSuite suite = suiteRepository.findById(suiteId)
                .orElseThrow(() -> new NotFoundException("Suite " + suiteId + " not found"));
        return suite.accept(new TreeBuilderVisitor());
    }

    @Transactional(readOnly = true)
    public TreeNodeResponse getScenarioTree(Long scenarioId) {
        Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new NotFoundException("Scenario " + scenarioId + " not found"));
        return scenario.accept(new TreeBuilderVisitor());
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSuiteSummary(Long suiteId) {
        TestSuite suite = suiteRepository.findById(suiteId)
                .orElseThrow(() -> new NotFoundException("Suite " + suiteId + " not found"));
        return suite.accept(new SummaryVisitor());
    }

    @Transactional(readOnly = true)
    public SummaryResponse getScenarioSummary(Long scenarioId) {
        Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new NotFoundException("Scenario " + scenarioId + " not found"));
        return scenario.accept(new SummaryVisitor());
    }
}