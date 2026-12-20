package com.example.proj;

import com.example.proj.repository.TestSuiteRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TreeApiRegressionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestSuiteRepository suiteRepository;

    private long suiteId;
    private long painId;

    @BeforeEach
    void setUp() throws Exception {
        suiteRepository.deleteAll();

        suiteId = create("/api/suites",
                "{\"name\":\"Teste durere\",\"description\":\"Suita demo\"}");
        painId = create("/api/suites/" + suiteId + "/scenarios",
                "{\"name\":\"Durere in piept\"}");
        long traumaId = create("/api/suites/" + suiteId + "/scenarios",
                "{\"name\":\"Traumatisme usoare\"}");

        addCase(painId, "Barbat, 60 ani", 1, 2, 5);
        addCase(painId, "Femeie, 25 ani", 4, 4, 10);
        addCase(traumaId, "Copil, 8 ani", 5, 5, 9);
    }

    @Test
    void listSuitesReturnsSavedSuite() throws Exception {
        mockMvc.perform(get("/api/suites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Teste durere"))
                .andExpect(jsonPath("$[0].description").value("Suita demo"));
    }

    @Test
    void getCaseReturnsSavedData() throws Exception {
        long id = addCase(painId, "Pacient nou", 3, 3, 8);

        mockMvc.perform(get("/api/cases/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientDescription").value("Pacient nou"))
                .andExpect(jsonPath("$.score").value(8))
                .andExpect(jsonPath("$.correct").value(true));
    }

    @Test
    void suiteTreeContainsScenariosAndCases() throws Exception {
        mockMvc.perform(get("/api/suites/" + suiteId + "/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("SUITE"))
                .andExpect(jsonPath("$.children[*].name",
                        containsInAnyOrder("Durere in piept", "Traumatisme usoare")))
                .andExpect(jsonPath("$.children[*].children[*].name",
                        containsInAnyOrder("Barbat, 60 ani", "Femeie, 25 ani", "Copil, 8 ani")));
    }

    @Test
    void scenarioSummaryIsCorrect() throws Exception {
        mockMvc.perform(get("/api/scenarios/" + painId + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseCount").value(2))
                .andExpect(jsonPath("$.averageScore").value(7.5))
                .andExpect(jsonPath("$.accuracyPercent").value(50.0));
    }

    @Test
    void suiteSummaryIsCorrect() throws Exception {
        mockMvc.perform(get("/api/suites/" + suiteId + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scenarioCount").value(2))
                .andExpect(jsonPath("$.caseCount").value(3))
                .andExpect(jsonPath("$.averageScore").value(8.0))
                .andExpect(jsonPath("$.accuracyPercent").value(66.67))
                .andExpect(jsonPath("$.bestScenario").value("Traumatisme usoare"))
                .andExpect(jsonPath("$.worstScenario").value("Durere in piept"));
    }

    @Test
    void missingSuiteReturns404() throws Exception {
        mockMvc.perform(get("/api/suites/999999/tree"))
                .andExpect(status().isNotFound());
    }

    private long addCase(long scenarioId, String patient, int expected, int llm, int score)
            throws Exception {
        String body = """
                {"patientDescription":"%s","expectedLevel":%d,
                 "llmOutput":"Nivel %d","llmLevel":%d,"score":%d}
                """.formatted(patient, expected, llm, llm, score);
        return create("/api/scenarios/" + scenarioId + "/cases", body);
    }

    private long create(String url, String body) throws Exception {
        String response = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }
}