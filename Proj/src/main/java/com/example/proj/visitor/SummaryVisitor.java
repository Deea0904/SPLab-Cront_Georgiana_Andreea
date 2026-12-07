package com.example.proj.visitor;

import com.example.proj.dto.SummaryResponse;
import com.example.proj.model.NodeVisitor;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.model.TestSuite;

import java.util.Comparator;
import java.util.List;

/** Calculeaza scorul mediu si acuratetea pentru un nod si subarborele lui. */
public class SummaryVisitor implements NodeVisitor<SummaryResponse> {

    @Override
    public SummaryResponse visit(TestSuite suite) {
        List<TestCase> allCases = suite.getScenarios().stream()
                .flatMap(s -> s.getCases().stream())
                .toList();

        List<SummaryResponse> scenarioSummaries = suite.getScenarios().stream()
                .map(s -> s.accept(this))
                .filter(s -> s.caseCount() > 0)
                .toList();

        Comparator<SummaryResponse> byScore =
                Comparator.comparingDouble(SummaryResponse::averageScore);
        String best = scenarioSummaries.stream().max(byScore)
                .map(SummaryResponse::name).orElse(null);
        String worst = scenarioSummaries.stream().min(byScore)
                .map(SummaryResponse::name).orElse(null);

        return build(suite.getId(), "SUITE", suite.getName(),
                suite.getScenarios().size(), allCases, best, worst);
    }

    @Override
    public SummaryResponse visit(Scenario scenario) {
        return build(scenario.getId(), "SCENARIO", scenario.getName(),
                0, scenario.getCases(), null, null);
    }

    @Override
    public SummaryResponse visit(TestCase testCase) {
        return build(testCase.getId(), "CASE", testCase.getName(),
                0, List.of(testCase), null, null);
    }

    private SummaryResponse build(Long id, String type, String name, int scenarioCount,
                                  List<TestCase> cases, String best, String worst) {
        int total = cases.size();
        double average = cases.stream().mapToInt(TestCase::getScore).average().orElse(0);
        long correct = cases.stream().filter(TestCase::isCorrect).count();
        double accuracy = total == 0 ? 0 : 100.0 * correct / total;
        return new SummaryResponse(id, type, name, scenarioCount, total,
                round(average), round(accuracy), best, worst);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}