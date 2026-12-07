package com.example.proj.model;

public interface NodeVisitor<R> {
    R visit(TestSuite suite);
    R visit(Scenario scenario);
    R visit(TestCase testCase);
}