package com.example.proj.model;

import java.util.List;

public interface TestNode {
    Long getId();
    String getName();
    List<? extends TestNode> getChildren();
    <R> R accept(NodeVisitor<R> visitor);
}