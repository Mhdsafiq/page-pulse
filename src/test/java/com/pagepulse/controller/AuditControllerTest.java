package com.pagepulse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pagepulse.dto.AuditData;
import com.pagepulse.dto.AuditRequest;
import com.pagepulse.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditService auditService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAuditSuccess() throws Exception {
        AuditData mockData = AuditData.builder()
                .url("https://openai.com")
                .statusCode(200)
                .build();

        when(auditService.auditUrl(anyString())).thenReturn(mockData);

        AuditRequest request = new AuditRequest("https://openai.com");

        mockMvc.perform(post("/api/v1/audit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.url").value("https://openai.com"));
    }

    @Test
    void testAuditInvalidUrl() throws Exception {
        AuditRequest request = new AuditRequest("http://localhost");

        mockMvc.perform(post("/api/v1/audit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("INVALID_URL"));
    }
}
