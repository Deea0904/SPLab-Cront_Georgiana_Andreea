package com.example.proj.visitor;

import com.example.proj.dto.TreeNodeResponse;
import com.example.proj.model.NodeVisitor;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.model.TestNode;
import com.example.proj.model.TestSuite;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Transforma un nod si subarborele lui intr-un TreeNodeResponse. */
public class TreeBuilderVisitor implements NodeVisitor<TreeNodeResponse> {

    @Override
    public TreeNodeResponse visit(TestSuite suite) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("description", suite.getDescription());
        return new TreeNodeResponse(suite.getId(), "SUITE", suite.getName(),
                details, childrenOf(suite));
    }

    @Override
    public TreeNodeResponse visit(Scenario scenario) {
        return new TreeNodeResponse(scenario.getId(), "SCENARIO", scenario.getName(),
                new LinkedHashMap<>(), childrenOf(scenario));
    }

    @Override
    public TreeNodeResponse visit(TestCase testCase) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("expectedLevel", testCase.getExpectedLevel());
        details.put("llmOutput", testCase.getLlmOutput());
        details.put("llmLevel", testCase.getLlmLevel());
        details.put("score", testCase.getScore());
        details.put("correct", testCase.isCorrect());
        return new TreeNodeResponse(testCase.getId(), "CASE", testCase.getName(),
                details, List.of());
    }

    private List<TreeNodeResponse> childrenOf(TestNode node) {
        return node.getChildren().stream()
                .map(child -> child.accept(this))
                .toList();
    }
}