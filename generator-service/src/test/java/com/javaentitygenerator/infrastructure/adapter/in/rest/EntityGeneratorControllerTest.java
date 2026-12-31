package com.javaentitygenerator.infrastructure.adapter.in.rest;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EntityGeneratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntityGeneratedEventPublisher eventPublisher;

    @Test
    void shouldGenerateEntity() throws Exception {
        generate("""
                {"entityName":"Commande","idType":"UUID",
                 "fields":[{"name":"reference","type":"String"},
                           {"name":"montant","type":"BigDecimal"}]}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.language").value("Java"))
                .andExpect(jsonPath("$.entityName").value("Commande"))
                .andExpect(jsonPath("$.generatedCode",
                        containsString("public class Commande")))
                .andExpect(jsonPath("$.generatedCode",
                        containsString("private BigDecimal montant;")));

        verify(eventPublisher).publish(any());
    }

    @Test
    void shouldRejectUnknownType() throws Exception {
        assertBadRequest("""
                {"entityName":"Commande","idType":"Money","fields":[]}
                """, "Money");
    }

    @Test
    void shouldRejectInvalidEntityName() throws Exception {
        assertBadRequest("""
                {"entityName":"commande","idType":"UUID","fields":[]}
                """, "Invalid entity name");
    }

    @Test
    void shouldRejectDuplicateFields() throws Exception {
        assertBadRequest("""
                {"entityName":"Commande","idType":"UUID",
                 "fields":[{"name":"ref","type":"String"},
                           {"name":"Ref","type":"Long"}]}
                """, "Duplicate field");
    }

    @Test
    void shouldRejectMissingValues() throws Exception {
        assertBadRequest("{}", "obligatoire");
    }

    @Test
    void shouldRejectNullField() throws Exception {
        assertBadRequest("""
                {"entityName":"Commande","idType":"UUID","fields":[null]}
                """, "null");
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        assertBadRequest("{", "JSON invalide");
    }

    @Test
    void shouldListFieldTypes() throws Exception {
        mockMvc.perform(get("/api/entities/field-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$[0]").value("String"));
    }

    @Test
    void shouldReportHealth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldAllowLocalFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/entities/generate")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin", "http://localhost:5500"));
    }

    private ResultActions generate(String json) throws Exception {
        return mockMvc.perform(post("/api/entities/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private void assertBadRequest(String json, String messagePart) throws Exception {
        generate(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message", containsString(messagePart)));

        verify(eventPublisher, never()).publish(any());
    }
}
