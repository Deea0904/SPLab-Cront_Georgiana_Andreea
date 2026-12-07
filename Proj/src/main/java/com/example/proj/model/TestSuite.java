package com.example.proj.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class TestSuite implements TestNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @OneToMany(mappedBy = "suite", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Scenario> scenarios = new ArrayList<>();

    protected TestSuite() { }

    public TestSuite(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void addScenario(Scenario scenario) {
        scenario.setSuite(this);
        scenarios.add(scenario);
    }

    @Override public Long getId() { return id; }
    @Override public String getName() { return name; }
    public String getDescription() { return description; }
    public List<Scenario> getScenarios() { return scenarios; }
    @Override public List<Scenario> getChildren() { return scenarios; }
    @Override public <R> R accept(NodeVisitor<R> visitor) { return visitor.visit(this); }
}