package com.example.proj.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Scenario implements TestNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suite_id")
    private TestSuite suite;

    @OneToMany(mappedBy = "scenario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestCase> cases = new ArrayList<>();

    protected Scenario() { }

    public Scenario(String name) {
        this.name = name;
    }

    public void addCase(TestCase testCase) {
        testCase.setScenario(this);
        cases.add(testCase);
    }

    @Override public Long getId() { return id; }
    @Override public String getName() { return name; }
    public TestSuite getSuite() { return suite; }
    void setSuite(TestSuite suite) { this.suite = suite; }
    public List<TestCase> getCases() { return cases; }
    @Override public List<TestCase> getChildren() { return cases; }
    @Override public <R> R accept(NodeVisitor<R> visitor) { return visitor.visit(this); }
}