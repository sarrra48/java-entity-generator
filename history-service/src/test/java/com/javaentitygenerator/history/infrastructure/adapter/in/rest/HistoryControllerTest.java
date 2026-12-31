package com.javaentitygenerator.history.infrastructure.adapter.in.rest;

import com.javaentitygenerator.history.application.port.in.RecordGenerationUseCase;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RecordGenerationUseCase recordGeneration;

    @Test
    void shouldExposeHistory() throws Exception {
        UUID id = UUID.randomUUID();
        recordGeneration.record(new GenerationRecord(
                id, "Facture", "Long", Instant.parse("2026-12-30T10:00:00Z"), "SUCCESS"));

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entityName").value("Facture"));

        mockMvc.perform(get("/api/history/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idType").value("Long"))
                .andExpect(jsonPath("$.generatedAt").value("2026-12-30T10:00:00Z"));
    }

    @Test
    void shouldReturnErrorsForUnknownOrInvalidIds() throws Exception {
        mockMvc.perform(get("/api/history/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/history/abc"))
                .andExpect(status().isBadRequest());
    }
}
