package com.example.proj.visitor;

import com.example.proj.dto.SummaryResponse;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.model.TestSuite;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SummaryVisitorTest {

    private final SummaryVisitor visitor = new SummaryVisitor();

    @Test
    void calculatesAverageAndAccuracy() {
        Scenario scenario = new Scenario("Durere");
        scenario.addCase(new TestCase("A", 1, "Nivel 2", 2, 5));
        scenario.addCase(new TestCase("B", 4, "Nivel 4", 4, 10));

        SummaryResponse result = scenario.accept(visitor);

        assertEquals(2, result.caseCount());
        assertEquals(7.5, result.averageScore());
        assertEquals(50.0, result.accuracyPercent());
    }

    @Test
    void emptyScenarioReturnsZero() {
        SummaryResponse result = new Scenario("Gol").accept(visitor);

        assertEquals(0, result.caseCount());
        assertEquals(0.0, result.averageScore());
        assertEquals(0.0, result.accuracyPercent());
    }

    @Test
    void emptyScenarioIsIgnoredForBestAndWorst() {
        Scenario full = new Scenario("Cu cazuri");
        full.addCase(new TestCase("A", 3, "Nivel 3", 3, 8));
        TestSuite suite = new TestSuite("Suita", null);
        suite.addScenario(full);
        suite.addScenario(new Scenario("Gol"));

        SummaryResponse result = suite.accept(visitor);

        assertEquals(2, result.scenarioCount());
        assertEquals("Cu cazuri", result.bestScenario());
        assertEquals("Cu cazuri", result.worstScenario());
    }

    @Test
    void emptySuiteHasNoBestOrWorst() {
        SummaryResponse result = new TestSuite("Goala", null).accept(visitor);

        assertNull(result.bestScenario());
        assertNull(result.worstScenario());
    }
}