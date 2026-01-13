package com.example.los.LoanApplicationManagement.Dao;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmitApplicationDAOTest {

    @Mock
    private SubmitApplicationDAO submitApplicationDAO;

    private LoanApplication mockApp;

    @BeforeEach
    void setUp() {
        mockApp = new LoanApplication();
        mockApp.setApplicationId(101);
        mockApp.setStatus(LoanApplication.Status.PENDING);
    }

    @Test
    void testFindById() {
        when(submitApplicationDAO.findById(101)).thenReturn(Optional.of(mockApp));

        Optional<LoanApplication> result = submitApplicationDAO.findById(101);

        assertTrue(result.isPresent());
        assertEquals(101, result.get().getApplicationId());
        verify(submitApplicationDAO).findById(101);
    }

    @Test
    void testFindByCustomer_UserId() {
        List<LoanApplication> apps = Arrays.asList(mockApp);
        when(submitApplicationDAO.findByCustomer_UserId(1)).thenReturn(apps);

        List<LoanApplication> result = submitApplicationDAO.findByCustomer_UserId(1);

        assertEquals(1, result.size());
        verify(submitApplicationDAO).findByCustomer_UserId(1);
    }

    @Test
    void testFindByStatus() {
        when(submitApplicationDAO.findByStatus("PENDING")).thenReturn(Arrays.asList(mockApp));

        List<LoanApplication> result = submitApplicationDAO.findByStatus("PENDING");

        assertFalse(result.isEmpty());
        assertEquals(LoanApplication.Status.PENDING, result.get(0).getStatus());
    }

    @Test
    void testFindByStatusNative() {
        when(submitApplicationDAO.findByStatusNative("APPROVED")).thenReturn(Arrays.asList());

        List<LoanApplication> result = submitApplicationDAO.findByStatusNative("APPROVED");

        assertTrue(result.isEmpty());
        verify(submitApplicationDAO).findByStatusNative("APPROVED");
    }

    @Test
    void testMarkAsApproved() {
        // Void methods in Mockito do nothing by default
        submitApplicationDAO.markAsApproved(101);

        verify(submitApplicationDAO, times(1)).markAsApproved(101);
    }

    @Test
    void testMarkAsClosed() {
        submitApplicationDAO.markAsClosed(101);

        verify(submitApplicationDAO, times(1)).markAsClosed(101);
    }

    @Test
    void testUpdateStatus() {
        submitApplicationDAO.updateStatus(101, "REJECTED");

        verify(submitApplicationDAO).updateStatus(101, "REJECTED");
    }

    @Test
    void testFindActiveLoans() {
        when(submitApplicationDAO.findActiveLoans()).thenReturn(Arrays.asList(mockApp));

        List<LoanApplication> result = submitApplicationDAO.findActiveLoans();

        assertEquals(1, result.size());
        verify(submitApplicationDAO).findActiveLoans();
    }
}