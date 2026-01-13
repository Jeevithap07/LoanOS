package com.example.los.controller;

import com.example.los.LoanApplicationManagement.Controller.SubmitApplicationController;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.RepaymentManagement.Dao.RepaymentDao;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.CreditEvaluation.Service.CreditService;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubmitApplicationController.class)
public class SubmitApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmitApplicationService submitApplicationService;

    @MockitoBean
    private RepaymentDao repaymentDao;

    @MockitoBean
    private CreditService creditService;

    private User mockUser;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setUserId(1);
        session = new MockHttpSession();
    }

    /**
     * Test for showApplication()
     */
    @Test
    void testShowApplication() throws Exception {
        mockMvc.perform(get("/api/loan_application"))
                .andExpect(status().isOk())
                .andExpect(view().name("LoanApplication"))
                .andExpect(model().attributeExists("loanapplication"));
    }

    /**
     * Test for showManagePage()
     */
    @Test
    void testShowManagePage() throws Exception {
        mockMvc.perform(get("/api/customer/status"))
                .andExpect(status().isOk())
                .andExpect(view().name("ManageApplications"));
    }

    /**
     * Test for getAllApplications() - Unauthorized (No Session)
     */
    @Test
    void testGetAllApplications_NoSession() throws Exception {
        mockMvc.perform(get("/api/applications/list"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    /**
     * Test for getAllApplications() - Success with Dynamic Status Logic (CLOSED)
     */
    @Test
    void testGetAllApplications_Success() throws Exception {
        session.setAttribute("loggedInUser", mockUser);

        LoanApplication app = new LoanApplication();
        app.setApplicationId(101);
        app.setStatus(LoanApplication.Status.APPROVED);

        List<LoanApplication> appList = new ArrayList<>();
        appList.add(app);

        when(submitApplicationService.getApplicationsByUserId(1)).thenReturn(appList);
        // Mocking: APPROVED but no PENDING EMIs and has some EMIs => Should become CLOSED
        when(repaymentDao.findByLoanIdAndPaymentStatus(101, "PENDING")).thenReturn(new ArrayList<>());
        when(repaymentDao.findByLoanId(101)).thenReturn(List.of(new Repayment()));

        mockMvc.perform(get("/api/applications/list").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("AllApplications"))
                .andExpect(model().attributeExists("applications"));

        // Verify status was updated to CLOSED by the controller logic
        assert(app.getStatus() == LoanApplication.Status.CLOSED);
    }

    /**
     * Test for getApplicationById() - Found
     */
    @Test
    void testGetApplicationById_Found() throws Exception {
        LoanApplication app = new LoanApplication();
        app.setApplicationId(101);
        app.setStatus(LoanApplication.Status.PENDING);

        when(submitApplicationService.getApplicationById(101)).thenReturn(Optional.of(app));

        mockMvc.perform(get("/api/application/details").param("id", "101"))
                .andExpect(status().isOk())
                .andExpect(view().name("ApplicationDetails"))
                .andExpect(model().attribute("app", app));
    }

    /**
     * Test for getApplicationById() - Not Found
     */
    @Test
    void testGetApplicationById_NotFound() throws Exception {
        when(submitApplicationService.getApplicationById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/application/details").param("id", "999"))
                .andExpect(status().isOk())
                .andExpect(view().name("ManageApplications"))
                .andExpect(model().attributeExists("serverError"));
    }

    /**
     * Test for submitApplication() - Success path
     */
    @Test
    void testSubmitApplication_Success() throws Exception {
        session.setAttribute("loggedInUser", mockUser);

        // Create a valid object that satisfies all @NotNull and @Min constraints
        LoanApplication loanApp = new LoanApplication();
        loanApp.setApplicationId(55);
        loanApp.setLoanAmount(new java.math.BigDecimal("5000.00"));
        loanApp.setLoanType(LoanApplication.LoanType.Personal);
        loanApp.setCustomer(mockUser); // Matches the @NotNull on customer

        // Stub the service to return true
        when(submitApplicationService.submitApplication(any(LoanApplication.class))).thenReturn(true);

        mockMvc.perform(post("/api/loan/apply")
                        .session(session)
                        // You must pass parameters to satisfy the BindingResult validation
                        .param("loanAmount", "5000.00")
                        .param("loanType", "Personal")
                        .flashAttr("loanapplication", loanApp))
                .andExpect(status().isOk())
                .andExpect(view().name("LoanApplicationSubmitted")) // Should now pass!
                .andExpect(model().attribute("loanId", 55))
                .andExpect(request().sessionAttribute("applicationId", 55));

        verify(creditService, times(1)).evaluateCreditScore(1);
    }

    /**
     * Test for submitApplication() - Validation Failure
     */
    @Test
    void testSubmitApplication_ValidationFailure() throws Exception {
        session.setAttribute("loggedInUser", mockUser);

        // Use .param() to simulate form data that violates constraints
        mockMvc.perform(post("/api/loan/apply")
                        .session(session)
                        .param("loanAmount", "-100") // This must match the field name in LoanApplication
                        .flashAttr("loanapplication", new LoanApplication()))
                .andExpect(status().isOk())
                .andExpect(view().name("LoanApplication")) // Now it should enter result.hasErrors()
                .andExpect(model().attributeExists("serverError"));
    }
}