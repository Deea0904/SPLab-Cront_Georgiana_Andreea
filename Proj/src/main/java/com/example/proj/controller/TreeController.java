package com.example.proj.controller;

import com.example.proj.dto.*;
import com.example.proj.service.TestTreeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TreeController {

    private final TestTreeService service;

    public TreeController(TestTreeService service) {
        this.service = service;
    }

    @PostMapping("/suites")
    @ResponseStatus(HttpStatus.CREATED)
    public SuiteResponse addSuite(@Valid @RequestBody CreateSuiteRequest request) {
        return service.addSuite(request);
    }

    @GetMapping("/suites")
    public List<SuiteResponse> listSuites() {
        return service.listSuites();
    }

    @PostMapping("/suites/{suiteId}/scenarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ScenarioResponse addScenario(@PathVariable Long suiteId,
                                        @Valid @RequestBody CreateScenarioRequest request) {
        return service.addScenario(suiteId, request);
    }

    @PostMapping("/scenarios/{scenarioId}/cases")
    @ResponseStatus(HttpStatus.CREATED)
    public CaseResponse addCase(@PathVariable Long scenarioId,
                                @Valid @RequestBody CreateCaseRequest request) {
        return service.addCase(scenarioId, request);
    }

    @GetMapping("/cases/{id}")
    public CaseResponse getCase(@PathVariable Long id) {
        return service.getCase(id);
    }

    @GetMapping("/suites/{suiteId}/tree")
    public TreeNodeResponse getSuiteTree(@PathVariable Long suiteId) {
        return service.getSuiteTree(suiteId);
    }

    @GetMapping("/scenarios/{scenarioId}/tree")
    public TreeNodeResponse getScenarioTree(@PathVariable Long scenarioId) {
        return service.getScenarioTree(scenarioId);
    }

    @GetMapping("/suites/{suiteId}/summary")
    public SummaryResponse getSuiteSummary(@PathVariable Long suiteId) {
        return service.getSuiteSummary(suiteId);
    }

    @GetMapping("/scenarios/{scenarioId}/summary")
    public SummaryResponse getScenarioSummary(@PathVariable Long scenarioId) {
        return service.getScenarioSummary(scenarioId);
    }
}