package com.example.los.controller;

import com.example.los.ApprovalandDisbursement.Controller.ApprovalController;
import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.ApprovalandDisbursement.Service.ApprovalService;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import com.example.los.CreditEvaluation.Service.CreditService; // Imported to resolve startup error
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApprovalController.class)
public class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalService approvalService;

    @MockitoBean
    private SubmitApplicationService submitApplicationService;

    @MockitoBean
    private ApprovalDao approvalDao;

    /**
     * FIX: This mock is required because your main class (LosApplication)
     * tries to initialize a database bean that depends on CreditService.
     */
    @MockitoBean
    private CreditService creditService;

    // 1. Test: Pending Application Queue
    @Test
    void testShowApproveQueue() throws Exception {
        List<LoanApplication> mockList = new ArrayList<>();
        when(approvalService.getLoansByStatus("PENDING")).thenReturn(mockList);

        mockMvc.perform(get("/officer/approveApplication"))
                .andExpect(status().isOk())
                .andExpect(view().name("applicationActionCenter"))
                .andExpect(model().attribute("loanList", mockList))
                .andExpect(model().attribute("title", "Pending Application Queue"));
    }

    // 2. Test: Rejections History
    @Test
    void testShowRejections() throws Exception {
        List<LoanApplication> mockList = new ArrayList<>();
        when(approvalService.getLoansByStatus("REJECTED")).thenReturn(mockList);

        mockMvc.perform(get("/officer/rejections"))
                .andExpect(status().isOk())
                .andExpect(view().name("rejectionsLayout"))
                .andExpect(model().attribute("loanList", mockList))
                .andExpect(model().attribute("title", "Rejected Applications History"));
    }

    // 3. Test: Disbursement Logic (Null vs Not-Null Dates)
    @Test
    void testShowDisbursementQueue() throws Exception {
        Loan pendingLoan = new Loan();
        pendingLoan.setLoanStatus(Loan.LoanStatus.ACTIVE);
        pendingLoan.setDisbursementDate(null);

        Loan historyLoan = new Loan();
        historyLoan.setLoanStatus(Loan.LoanStatus.ACTIVE);
        historyLoan.setDisbursementDate(LocalDate.now());

        when(approvalService.getAllActiveLoans()).thenReturn(Arrays.asList(pendingLoan, historyLoan));

        mockMvc.perform(get("/officer/disburseFunds"))
                .andExpect(status().isOk())
                .andExpect(view().name("disbursementsLayout"))
                .andExpect(model().attributeExists("loanList"))
                .andExpect(model().attributeExists("historyList"))
                .andExpect(model().attribute("title", "Fund Disbursement Desk"));
    }

    // 4. Test: Search Functionality
    @Test
    void testSearchApplications() throws Exception {
        when(approvalService.searchLoans(anyString(), anyString())).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/officer/search")
                        .param("searchTerm", "LOAN123")
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchLayout"))
                .andExpect(model().attribute("searchTerm", "LOAN123"));
    }

    // 5. Test: Review Form Redirection
    @Test
    void testReviewLoan_Found() throws Exception {
        Loan mockLoan = new Loan();
        when(approvalService.getLoanById(1)).thenReturn(mockLoan);

        mockMvc.perform(get("/officer/reviewLoan/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("loanReviewForm"))
                .andExpect(model().attribute("loan", mockLoan));
    }

    @Test
    void testReviewLoan_NotFound_Redirects() throws Exception {
        when(approvalService.getLoanById(99)).thenReturn(null);

        mockMvc.perform(get("/officer/reviewLoan/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/officer/disburseFunds"));
    }

    // 6. Test: Status Updates (Post Requests)
    @Test
    void testUpdateStatus_Approve() throws Exception {
        mockMvc.perform(post("/officer/updateStatus")
                        .param("id", "1")
                        .param("action", "APPROVE"))
                .andExpect(status().isOk())
                .andExpect(content().string("APPROVED_SUCCESS"));

        verify(approvalService).approveApplication(1);
    }

    @Test
    void testUpdateStatus_Reject() throws Exception {
        mockMvc.perform(post("/officer/updateStatus")
                        .param("id", "1")
                        .param("action", "REJECT"))
                .andExpect(status().isOk())
                .andExpect(content().string("REJECTED_SUCCESS"));

        verify(approvalService).rejectApplication(1);
    }

    @Test
    void testUpdateStatus_Exception() throws Exception {
        doThrow(new RuntimeException("Database Error")).when(approvalService).approveApplication(anyInt());

        mockMvc.perform(post("/officer/updateStatus")
                        .param("id", "1")
                        .param("action", "APPROVE"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Error: Database Error"));
    }

    // 7. Test: Execute Disbursement Action
    @Test
    void testExecuteDisbursement() throws Exception {
        mockMvc.perform(post("/officer/executeDisbursement")
                        .param("id", "101"))
                .andExpect(status().isOk())
                .andExpect(content().string("SUCCESS"));

        verify(approvalService).executeDisbursement(101);
    }
}