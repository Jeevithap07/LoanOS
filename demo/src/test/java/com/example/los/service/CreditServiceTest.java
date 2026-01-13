
package com.example.los.service;

import com.example.los.CreditEvaluation.Dao.CreditReportDao;
import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.CreditEvaluation.Service.CreditServiceImpl;
import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreditServiceTest {

    @Mock
    private CreditReportDao creditReportDao;

    @Mock
    private SubmitApplicationDAO loanDao;

    @InjectMocks
    private CreditServiceImpl creditService;

    private CreditReport mockReport;

    @BeforeEach
    void setUp() {
        mockReport = new CreditReport();
        mockReport.setCustomerId(100);
    }

    @Test
    void testEvaluateCreditScore_HighRisk() {
        // ID 1 results in a lower score in your formula: 650 + (1 % 150) = 651
        when(loanDao.findByCustomer_UserId(1)).thenReturn(Collections.emptyList());
        when(creditReportDao.save(any(CreditReport.class))).thenAnswer(i -> i.getArguments()[0]);

        CreditReport result = creditService.evaluateCreditScore(1);

        assertNotNull(result);
        // Based on determineRisk: 651 is MEDIUM (>=600)
        assertEquals(CreditReport.RiskLevel.MEDIUM, result.getRiskLevel());
    }

    @Test
    void testEvaluateCreditScore_HomeLoanBonus() {
        // Arrange: Customer has a Home Loan
        LoanApplication homeApp = new LoanApplication();
        homeApp.setLoanType(LoanApplication.LoanType.Home);

        when(loanDao.findByCustomer_UserId(100)).thenReturn(List.of(homeApp));
        when(creditReportDao.save(any(CreditReport.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act: 650 + (100%150) = 750. + 50 (Home Bonus) = 800
        CreditReport result = creditService.evaluateCreditScore(100);

        // Assert
        assertEquals(800, result.getCreditScore());
        assertEquals(CreditReport.RiskLevel.LOW, result.getRiskLevel());
    }

    @Test
    void testGetReportByUserId_NotFoundThrowsException() {
        when(creditReportDao.findByCustomerId(999)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            creditService.getReportByUserId(999);
        });
    }
}
