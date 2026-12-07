package com.example.proj.dto;

/** Rezumat pentru un nod: numere de noduri, scor mediu si acuratete. */
public record SummaryResponse(Long id, String type, String name,
                              int scenarioCount, int caseCount,
                              double averageScore, double accuracyPercent,
                              String bestScenario, String worstScenario) {
}