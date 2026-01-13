package com.example.los.controller;

import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.CreditEvaluation.Service.CreditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CreditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreditService creditService;

    @Test
    void testGetReport_ReturnsParticularJsonMessage() throws Exception {
        // 1. Setup Mock Data
        CreditReport mockReport = new CreditReport();
        mockReport.setCreditScore(702);
        mockReport.setRiskLevel(CreditReport.RiskLevel.MEDIUM);

        when(creditService.getReportByUserId(2)).thenReturn(mockReport);

        // 2. Perform Request and Print Response to Console
        mockMvc.perform(get("/officer/credit/report/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print()) // THIS WILL SHOW YOUR MESSAGE IN THE CONSOLE
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.score").value(702))
                .andExpect(jsonPath("$.data.status").value("Assessment retrieved successfully"));
    }
}