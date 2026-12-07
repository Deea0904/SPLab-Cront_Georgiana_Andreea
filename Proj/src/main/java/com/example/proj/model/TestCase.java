package com.example.proj.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class TestCase implements TestNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2000)
    private String patientDescription;   // pacient fictiv

    private int expectedLevel;           // 1-5, nivelul corect

    @Column(length = 4000)
    private String llmOutput;            // raspuns introdus manual

    private int llmLevel;                // 1-5, nivelul dat de model
    private int score;                   // 0-10

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;

    protected TestCase() { }

    public TestCase(String patientDescription, int expectedLevel,
                    String llmOutput, int llmLevel, int score) {
        this.patientDescription = patientDescription;
        this.expectedLevel = expectedLevel;
        this.llmOutput = llmOutput;
        this.llmLevel = llmLevel;
        this.score = score;
    }

    public boolean isCorrect() { return expectedLevel == llmLevel; }

    @Override public Long getId() { return id; }
    @Override public String getName() { return patientDescription; }
    public String getPatientDescription() { return patientDescription; }
    public int getExpectedLevel() { return expectedLevel; }
    public String getLlmOutput() { return llmOutput; }
    public int getLlmLevel() { return llmLevel; }
    public int getScore() { return score; }
    public Scenario getScenario() { return scenario; }
    void setScenario(Scenario scenario) { this.scenario = scenario; }
    @Override public List<TestNode> getChildren() { return List.of(); }
    @Override public <R> R accept(NodeVisitor<R> visitor) { return visitor.visit(this); }
}