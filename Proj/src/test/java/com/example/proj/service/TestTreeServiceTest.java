package com.example.proj.service;

import com.example.proj.command.CommandExecutor;
import com.example.proj.dto.CaseResponse;
import com.example.proj.dto.CreateCaseRequest;
import com.example.proj.dto.CreateScenarioRequest;
import com.example.proj.exception.NotFoundException;
import com.example.proj.model.Scenario;
import com.example.proj.model.TestCase;
import com.example.proj.repository.ScenarioRepository;
import com.example.proj.repository.TestCaseRepository;
import com.example.proj.repository.TestSuiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestTreeServiceTest {

    @Mock private TestSuiteRepository suiteRepository;
    @Mock private ScenarioRepository scenarioRepository;
    @Mock private TestCaseRepository caseRepository;

    private TestTreeService service;

    @BeforeEach
    void setUp() {
        service = new TestTreeService(new CommandExecutor(),
                suiteRepository, scenarioRepository, caseRepository);
    }

    @Test
    void addCaseLinksCaseToScenarioAndSavesIt() {
        Scenario scenario = new Scenario("Durere");
        when(scenarioRepository.findById(1L)).thenReturn(Optional.of(scenario));
        when(caseRepository.save(any(TestCase.class))).thenAnswer(i -> i.getArgument(0));

        CaseResponse result = service.addCase(1L,
                new CreateCaseRequest("Pacient", 2, "Nivel 2", 2, 9));

        assertTrue(result.correct());
        assertEquals(1, scenario.getCases().size());
        verify(caseRepository).save(any(TestCase.class));
    }

    @Test
    void addScenarioToMissingSuiteThrowsAndSavesNothing() {
        when(suiteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.addScenario(99L, new CreateScenarioRequest("X")));
        verify(scenarioRepository, never()).save(any());
    }

    @Test
    void getMissingCaseThrows() {
        when(caseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getCase(99L));
    }
}