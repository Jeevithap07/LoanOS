package com.example.los.controller;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication.Status;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import com.example.los.RepaymentManagement.Controller.RepaymentController;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.example.los.RepaymentManagement.Service.RepaymentService;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RepaymentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RepaymentService repaymentService;

    @Mock
    private ApprovalDao approvalDao;

    @Mock
    private SubmitApplicationService submitApplicationService;

    @InjectMocks
    private RepaymentController repaymentController;

    private MockHttpSession session;
    private User mockUser;

    @BeforeEach
    void setUp() {
        // 1. Create a ViewResolver to prevent Circular View Path errors
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/jsp/"); // Or whatever your prefix is
        viewResolver.setSuffix(".jsp");

        // 2. Build MockMvc with the view resolver
        mockMvc = MockMvcBuilders.standaloneSetup(repaymentController)
                .setViewResolvers(viewResolver)
                .build();

        session = new MockHttpSession();
        mockUser = new User();
        mockUser.setUserId(1);
        session.setAttribute("loggedInUser", mockUser);
    }

    // --- 1. myLoans Tests ---
    @Test
    void testShowMyLoans_Unauthenticated() throws Exception {
        session.removeAttribute("loggedInUser");
        mockMvc.perform(get("/api/loan/myLoans").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testShowMyLoans_ScheduleView() throws Exception {
        LoanApplication app = new LoanApplication();
        app.setApplicationId(101);
        app.setStatus(Status.APPROVED);

        when(submitApplicationService.getApplicationsByCustomerId(anyInt()))
                .thenReturn(Collections.singletonList(app));
        when(repaymentService.getUpcomingScheduleByAppId(101))
                .thenReturn(Collections.singletonList(new Repayment()));

        mockMvc.perform(get("/api/loan/myLoans").param("view", "schedule").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("loanSummary"))
                .andExpect(model().attributeExists("userLoans"));
    }

    // --- 2. viewSchedule Tests ---
    @Test
    void testViewSchedule_HasPendingEmis() throws Exception {
        when(submitApplicationService.getApplicationById(101)).thenReturn(Optional.of(new LoanApplication()));
        when(repaymentService.getUpcomingScheduleByAppId(101))
                .thenReturn(Collections.singletonList(new Repayment()));

        mockMvc.perform(get("/api/loan/viewSchedule").param("loanId", "101"))
                .andExpect(status().isOk())
                .andExpect(view().name("emischedule"));
    }

    @Test
    void testViewSchedule_NoPendingEmis_Waiting() throws Exception {
        LoanApplication app = new LoanApplication();
        app.setStatus(Status.PENDING);
        when(submitApplicationService.getApplicationById(101)).thenReturn(Optional.of(app));
        when(repaymentService.getUpcomingScheduleByAppId(101)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/loan/viewSchedule").param("loanId", "101"))
                .andExpect(status().isOk())
                .andExpect(view().name("noPendingEmis"))
                .andExpect(model().attribute("isSuccess", false));
    }

    // --- 3. paymentForm Tests ---
    @Test
    void testShowPaymentForm() throws Exception {
        mockMvc.perform(get("/api/loan/paymentForm")
                        .param("loanId", "101")
                        .param("amount", "1500.0")
                        .param("repaymentId", "50")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("paymentform"));
    }

    // --- 4. processPayment Tests ---
    @Test
    void testProcessPayment_Success() throws Exception {
        Loan loanRecord = new Loan();
        when(approvalDao.findByApplicationId(101)).thenReturn(loanRecord);

        mockMvc.perform(post("/api/loan/processPayment")
                        .param("repaymentId", "50")
                        .param("loanId", "101")
                        .param("paidAmount", "1500.0")
                        .param("paymentMode", "CASH")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("paymentconfirmation"))
                .andExpect(model().attributeExists("transactionId"));

        verify(repaymentService, times(1)).makeRepayment(eq(50), eq("CASH"));
    }

    // --- 5. history Tests ---
    @Test
    void testViewHistory() throws Exception {
        mockMvc.perform(get("/api/loan/history").param("loanId", "101").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("repaymenthistory"));
    }

    // --- 6. downloadSummary Tests ---
    @Test
    void testDownloadSummary_RedirectIfEmpty() throws Exception {
        mockMvc.perform(post("/api/loan/downloadSummary").param("loanId", "101").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/loan/downloadPage?loanId=101"));
    }

    @Test
    void testDownloadSummary_GeneratePdf() throws Exception {
        Repayment r = new Repayment();
        r.setRepaymentId(1);

        // Mock the history for the filter
        when(repaymentService.getRepaymentHistory(101)).thenReturn(Collections.singletonList(r));

        mockMvc.perform(post("/api/loan/downloadSummary")
                        .param("loanId", "101")
                        .param("selectedIds", "1")
                        .session(session))
                .andExpect(status().isOk());

        // Verify the service was called to generate the PDF
        verify(repaymentService).generatePdfSummary(anyList(), any());
    }

    // --- 7. dashboard Tests ---
    @Test
    void testGoToDashboard() throws Exception {
        mockMvc.perform(get("/api/loan/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"));
    }

    // --- 8. details Tests ---
    @Test
    void testShowLoanDetails_Found() throws Exception {
        LoanApplication app = new LoanApplication();
        when(submitApplicationService.getApplicationById(101)).thenReturn(Optional.of(app));

        mockMvc.perform(get("/api/loan/details").param("loanId", "101").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("loanDetails"));
    }

    // --- 9. downloadPage Tests ---
    @Test
    void testShowDownloadPage() throws Exception {
        mockMvc.perform(get("/api/loan/downloadPage").param("loanId", "101").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("downloadsummary"));
    }

    // --- 10. helpDesk Tests ---
    @Test
    void testShowHelpDesk() throws Exception {
        mockMvc.perform(get("/api/loan/support/help").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("helpdesk"));
    }
}