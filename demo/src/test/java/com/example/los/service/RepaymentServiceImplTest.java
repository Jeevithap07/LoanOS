package com.example.los.service;

import com.example.los.RepaymentManagement.Service.RepaymentServiceImpl;
import com.example.los.RepaymentManagement.Dao.RepaymentDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.RepaymentManagement.Entity.Repayment;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepaymentServiceImplTest {

    @Mock
    private RepaymentDao repaymentDao;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletOutputStream outputStream;

    @InjectMocks
    private RepaymentServiceImpl repaymentService;

    private Repayment sampleRepayment;
    private Loan sampleLoan;

    @BeforeEach
    void setUp() {
        sampleRepayment = new Repayment();
        sampleRepayment.setRepaymentId(1);
        sampleRepayment.setLoanId(101);
        sampleRepayment.setEmiAmount(new BigDecimal("5000.00"));
        sampleRepayment.setPaymentStatus("PENDING");

        sampleLoan = new Loan();
        sampleLoan.setLoanId(101);
        sampleLoan.setApplicationId(202);
        sampleLoan.setApprovedAmount(new BigDecimal("60000.00"));
    }

    @Test
    void testGetRepaymentHistory() {
        when(repaymentDao.findByLoanIdAndPaymentStatus(101, "PAID"))
                .thenReturn(Arrays.asList(sampleRepayment));

        List<Repayment> history = repaymentService.getRepaymentHistory(101);

        assertThat(history).hasSize(1);
        verify(repaymentDao).findByLoanIdAndPaymentStatus(101, "PAID");
    }

    @Test
    void testGetUpcomingSchedule() {
        when(repaymentDao.findByLoanIdAndPaymentStatus(101, "PENDING"))
                .thenReturn(Arrays.asList(sampleRepayment));

        List<Repayment> schedule = repaymentService.getUpcomingSchedule(101);

        assertThat(schedule).isNotEmpty();
        verify(repaymentDao).findByLoanIdAndPaymentStatus(101, "PENDING");
    }

    @Test
    void testMakeRepayment() {
        when(repaymentDao.findById(1)).thenReturn(Optional.of(sampleRepayment));

        repaymentService.makeRepayment(1, "UPI");

        assertThat(sampleRepayment.getPaymentStatus()).isEqualTo("PAID");
        assertThat(sampleRepayment.getPaymentMode()).isEqualTo("UPI");
        assertThat(sampleRepayment.getTransactionId()).startsWith("TXN-");
        verify(repaymentDao).save(sampleRepayment);
    }

    @Test
    void testGenerateInitialSchedule() {
        repaymentService.generateInitialSchedule(sampleLoan);

        // Verify that saveAll was called once with a list of 12 repayments
        verify(repaymentDao, times(1)).saveAll(argThat(list -> {
            List<Repayment> repayments = (List<Repayment>) list;
            return repayments.size() == 12 &&
                    repayments.get(0).getApplicationId().equals(202);
        }));
    }

    @Test
    void testIsLoanFullyPaid_True() {
        when(repaymentDao.findByLoanIdAndPaymentStatus(202, "PENDING"))
                .thenReturn(Arrays.asList()); // Empty list means no pending

        boolean isPaid = repaymentService.isLoanFullyPaid(202);

        assertThat(isPaid).isTrue();
    }

    @Test
    void testIsLoanFullyPaid_False() {
        when(repaymentDao.findByLoanIdAndPaymentStatus(202, "PENDING"))
                .thenReturn(Arrays.asList(sampleRepayment));

        boolean isPaid = repaymentService.isLoanFullyPaid(202);

        assertThat(isPaid).isFalse();
    }

    @Test
    void testGeneratePdfSummary() throws IOException {
        // Setup mock response output stream
        when(response.getOutputStream()).thenReturn(outputStream);

        sampleRepayment.setActualPaymentDate(LocalDate.now());
        List<Repayment> payments = Arrays.asList(sampleRepayment);

        repaymentService.generatePdfSummary(payments, response);

        // Verify that the output stream was touched
        verify(response).getOutputStream();
    }

    @Test
    void testDeleteRepayment() {
        repaymentService.deleteRepayment(1);
        verify(repaymentDao).deleteById(1);
    }
}