package com.example.demo.service;

import com.example.demo.dao.RepaymentDao;
import com.example.demo.entity.Repayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepaymentServiceImplTest {

    @Mock
    private RepaymentDao repaymentDao;

    @InjectMocks
    private RepaymentServiceImpl repaymentService;

    private Repayment mockRepayment;

    @BeforeEach
    void setUp() {
        mockRepayment = new Repayment();
        mockRepayment.setLoanId(1);
        mockRepayment.setPaymentStatus("PENDING");
    }

    @Test
    void testGetSuccessfulRepayments() {
        // Arrange
        List<Repayment> paidList = Arrays.asList(mockRepayment);
        when(repaymentDao.findByLoanIdAndPaymentStatus(1, "PAID")).thenReturn(paidList);

        // Act
        List<Repayment> result = repaymentService.getSuccessfulRepayments(1);

        // Assert
        assertEquals(1, result.size());
        verify(repaymentDao).findByLoanIdAndPaymentStatus(1, "PAID");
    }

    @Test
    void testGetUpcomingSchedule() {
        // Arrange
        List<Repayment> pendingList = Arrays.asList(mockRepayment);
        when(repaymentDao.findByLoanIdAndPaymentStatus(1, "PENDING")).thenReturn(pendingList);

        // Act
        List<Repayment> result = repaymentService.getUpcomingSchedule(1);

        // Assert
        assertEquals(1, result.size());
        verify(repaymentDao).findByLoanIdAndPaymentStatus(1, "PENDING");
    }

    @Test
    void testProcessPayment_Success() {
        // Arrange: Prepare a pending record to be "paid"
        List<Repayment> pendingRecords = new ArrayList<>();
        pendingRecords.add(mockRepayment);
        when(repaymentDao.findByLoanIdAndPaymentStatus(1, "PENDING")).thenReturn(pendingRecords);

        // Act
        repaymentService.processPayment(1, 1200.0);

        // Assert: Verify the logic inside processPayment
        assertEquals("PAID", mockRepayment.getPaymentStatus());
        assertEquals(BigDecimal.valueOf(1200.0), mockRepayment.getEmiAmount());
        assertNotNull(mockRepayment.getActualPaymentDate());
        assertNotNull(mockRepayment.getTransactionId());
        assertEquals("ONLINE", mockRepayment.getPaymentMode());

        // Verify that the repository save was called
        verify(repaymentDao).save(mockRepayment);
    }

    @Test
    void testProcessPayment_NoPendingRecords() {
        // Arrange: Return empty list
        when(repaymentDao.findByLoanIdAndPaymentStatus(1, "PENDING")).thenReturn(new ArrayList<>());

        // Act
        repaymentService.processPayment(1, 1200.0);

        // Assert: Verify that save was NEVER called because there was nothing to update
        verify(repaymentDao, never()).save(any(Repayment.class));
    }

    @Test
    void testDeleteRepayment() {
        // Act
        repaymentService.deleteRepayment(101);

        // Assert
        verify(repaymentDao).deleteById(101);
    }
}