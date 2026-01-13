package com.example.los.service;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.ApprovalandDisbursement.Entity.Loan.LoanStatus;
import com.example.los.ApprovalandDisbursement.Service.ApprovalServiceImpl;
import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.RepaymentManagement.Service.RepaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApprovalServiceImplTest {

    @Mock
    private ApprovalDao approvalDao;

    @Mock
    private SubmitApplicationDAO submitApplicationDAO;

    @Mock
    private RepaymentService repaymentService;

    @InjectMocks
    private ApprovalServiceImpl approvalService;

    private LoanApplication sampleApp;
    private Loan sampleLoan;

    @BeforeEach
    void setUp() {
        // Setup Sample Application using BigDecimal to avoid "incompatible types"
        sampleApp = new LoanApplication();
        sampleApp.setApplicationId(101);
        sampleApp.setLoanAmount(BigDecimal.valueOf(50000.0));

        // Setup Sample Loan
        sampleLoan = new Loan();
        sampleLoan.setLoanId(1);
        sampleLoan.setApplicationId(101);
        sampleLoan.setApprovedAmount(BigDecimal.valueOf(50000.0));
        sampleLoan.setLoanStatus(LoanStatus.ACTIVE);
    }

    // 1. Test approveApplication
    @Test
    void testApproveApplication() {
        when(submitApplicationDAO.findById(101)).thenReturn(Optional.of(sampleApp));

        approvalService.approveApplication(101);

        verify(submitApplicationDAO).markAsApproved(101);

        ArgumentCaptor<Loan> loanCaptor = ArgumentCaptor.forClass(Loan.class);
        verify(approvalDao).save(loanCaptor.capture());

        Loan savedLoan = loanCaptor.getValue();
        assertEquals(101, savedLoan.getApplicationId());
        // Use compareTo for BigDecimal to ignore scale (e.g., 50000.0 vs 50000.00)
        assertEquals(0, BigDecimal.valueOf(50000.0).compareTo(savedLoan.getApprovedAmount()));
        assertNull(savedLoan.getDisbursementDate());
    }

    // 2. Test getLoanById
    @Test
    void testGetLoanById() {
        when(approvalDao.findById(1)).thenReturn(Optional.of(sampleLoan));

        Loan result = approvalService.getLoanById(1);

        assertNotNull(result);
        assertEquals(1, result.getLoanId());
    }

    // 3. Test updateLoanStatus
    @Test
    void testUpdateLoanStatus() {
        when(approvalDao.findById(1)).thenReturn(Optional.of(sampleLoan));

        approvalService.updateLoanStatus(1, "CLOSED");

        assertEquals(LoanStatus.CLOSED, sampleLoan.getLoanStatus());
        verify(approvalDao).save(sampleLoan);
    }

    // 4. Test searchLoans (Filtering logic)
    @Test
    void testSearchLoans() {
        Loan loan2 = new Loan();
        loan2.setLoanId(2);
        loan2.setApplicationId(202);
        loan2.setLoanStatus(LoanStatus.CLOSED);

        when(approvalDao.findAll()).thenReturn(Arrays.asList(sampleLoan, loan2));

        // Search by term "101" and status "ACTIVE"
        List<Loan> results = approvalService.searchLoans("101", "ACTIVE");

        assertEquals(1, results.size());
        assertEquals(101, results.get(0).getApplicationId());
    }

    // 5. Test getAllActiveLoans
    @Test
    void testGetAllActiveLoans() {
        when(approvalDao.findByLoanStatus(LoanStatus.ACTIVE)).thenReturn(Arrays.asList(sampleLoan));

        List<Loan> results = approvalService.getAllActiveLoans();

        assertFalse(results.isEmpty());
        assertEquals(LoanStatus.ACTIVE, results.get(0).getLoanStatus());
    }

    // 6. Test getLoansByStatus (Native Query Routing)
    @Test
    void testGetLoansByStatus_Active() {
        // When status is ACTIVE, it calls findByStatusNative("APPROVED") per your service logic
        approvalService.getLoansByStatus("ACTIVE");
        verify(submitApplicationDAO).findByStatusNative("APPROVED");
    }

    @Test
    void testGetLoansByStatus_Rejected() {
        approvalService.getLoansByStatus("REJECTED");
        verify(submitApplicationDAO).findByStatusNative("REJECTED");
    }

    // 7. Test executeDisbursement
    @Test
    void testExecuteDisbursement() {
        when(approvalDao.findById(1)).thenReturn(Optional.of(sampleLoan));

        approvalService.executeDisbursement(1);

        assertNotNull(sampleLoan.getDisbursementDate());
        assertEquals(LocalDate.now(), sampleLoan.getDisbursementDate());
        verify(approvalDao).save(sampleLoan);
        verify(repaymentService).generateInitialSchedule(sampleLoan);
    }

    // 8. Test rejectApplication
    @Test
    void testRejectApplication() {
        when(submitApplicationDAO.existsById(101)).thenReturn(true);

        approvalService.rejectApplication(101);

        verify(submitApplicationDAO).markAsClosed(101);
    }

    // 9. Test getLoanByAppId
    @Test
    void testGetLoanByAppId() {
        when(approvalDao.findByApplicationId(101)).thenReturn(sampleLoan);

        Loan result = approvalService.getLoanByAppId(101);

        assertNotNull(result);
        assertEquals(101, result.getApplicationId());
    }
}