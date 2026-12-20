package com.example.proj.controller;

import com.example.proj.service.TestTreeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TreeController.class)
class TreeControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TestTreeService service;

    // pacient, nivel asteptat, nivel LLM, scor
    @ParameterizedTest
    @CsvSource({
            "Pacient, 0, 3, 5",
            "Pacient, 6, 3, 5",
            "Pacient, 3, 0, 5",
            "Pacient, 3, 6, 5",
            "Pacient, 3, 3, -1",
            "Pacient, 3, 3, 11",
            "'', 3, 3, 5"
    })
    void invalidCaseReturns400(String patient, int expected, int llm, int score)
            throws Exception {
        mockMvc.perform(post("/api/scenarios/1/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(caseJson(patient, expected, llm, score)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @CsvSource({"1, 1, 0", "5, 5, 10"})
    void boundaryValuesAreAccepted(int expected, int llm, int score) throws Exception {
        mockMvc.perform(post("/api/scenarios/1/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(caseJson("Pacient", expected, llm, score)))
                .andExpect(status().isCreated());
    }

    @Test
    void blankSuiteNameReturns400() throws Exception {
        mockMvc.perform(post("/api/suites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    private String caseJson(String patient, int expected, int llm, int score) {
        return """
                {"patientDescription":"%s","expectedLevel":%d,
                 "llmOutput":"Raspuns","llmLevel":%d,"score":%d}
                """.formatted(patient, expected, llm, score);
    }
}