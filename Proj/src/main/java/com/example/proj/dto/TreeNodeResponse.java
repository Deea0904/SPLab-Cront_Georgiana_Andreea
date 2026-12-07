package com.example.proj.dto;

import java.util.List;
import java.util.Map;


public record TreeNodeResponse(Long id, String type, String name,
                               Map<String, Object> details,
                               List<TreeNodeResponse> children) {
}