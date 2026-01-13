package com.example.los.controller;

import com.example.los.LoanApplicationManagement.Controller.UpdateApplicationController;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.LoanApplicationManagement.Service.UpdateApplicationService;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.CreditEvaluation.Service.CreditService; // Required to fix context error
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UpdateApplicationController.class)
public class UpdateApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateApplicationService updateService;

    /**
     * This MockitoBean is essential!
     * It satisfies the 'initDatabase' dependency in your main LosApplication class
     * so the test context can start without failing.
     */
    @MockitoBean
    private CreditService creditService;

    private User mockUser;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setUserId(1);
        mockUser.setUserName("testUser");
        session = new MockHttpSession();
    }

    // --- GET /api/application/edit TESTS ---

    @Test
    void testShowUpdatePage_Unauthenticated() throws Exception {
        // Test redirect logic when session is empty
        mockMvc.perform(get("/api/application/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testShowUpdatePage_Success() throws Exception {
        session.setAttribute("loggedInUser", mockUser);

        List<LoanApplication> rejectedApps = new ArrayList<>();
        LoanApplication app = new LoanApplication();
        app.setApplicationId(101);
        rejectedApps.add(app);

        when(updateService.getRejectedApplicationsByUserId(1)).thenReturn(rejectedApps);

        mockMvc.perform(get("/api/application/edit").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("UpdateApplication"))
                .andExpect(model().attribute("rejectedApps", rejectedApps))
                .andExpect(model().attributeDoesNotExist("selectedAppId"));
    }

    @Test
    void testShowUpdatePage_WithSelectedId() throws Exception {
        session.setAttribute("loggedInUser", mockUser);
        Integer selectedId = 500;

        mockMvc.perform(get("/api/application/edit")
                        .session(session)
                        .param("selectedId", selectedId.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedAppId", selectedId));
    }

    // --- POST /api/application/update TESTS ---

    @Test
    void testUpdateApplication_Success() throws Exception {
        Integer appId = 101;
        BigDecimal amount = new BigDecimal("5000.00");
        LoanApplication.LoanType type = LoanApplication.LoanType.Personal;

        // Mock the boolean return from service
        when(updateService.updateRejectedApplication(eq(appId), any(BigDecimal.class), eq(type)))
                .thenReturn(true);

        mockMvc.perform(post("/api/application/update")
                        .param("applicationId", appId.toString())
                        .param("loanAmount", amount.toString())
                        .param("loanType", type.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/applications/list"));
    }

    @Test
    void testUpdateApplication_Failure() throws Exception {
        Integer appId = 999;
        BigDecimal amount = new BigDecimal("1000.00");

        // Mock failure scenario
        when(updateService.updateRejectedApplication(anyInt(), any(), any())).thenReturn(false);

        mockMvc.perform(post("/api/application/update")
                        .param("applicationId", appId.toString())
                        .param("loanAmount", amount.toString())
                        .param("loanType", "Home"))
                .andExpect(status().isOk())
                .andExpect(view().name("UpdateApplication"))
                .andExpect(model().attribute("error", "Could not update. Please verify the Application selection and try again."));
    }
}