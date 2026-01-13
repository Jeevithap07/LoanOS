package com.example.los.LoanApplicationManagement.Service;

import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubmitApplicationServiceImplTest {

    @Mock
    private SubmitApplicationDAO submitApplicationDAO;

    @InjectMocks
    private SubmitApplicationServiceImpl service;

    private LoanApplication mockApp;

    @BeforeEach
    void setUp() {
        mockApp = new LoanApplication();
        mockApp.setApplicationId(101);
    }

    /**
     * Test successful submission
     */
    @Test
    void testSubmitApplication_Success() {
        when(submitApplicationDAO.save(any(LoanApplication.class))).thenReturn(mockApp);

        boolean result = service.submitApplication(mockApp);

        assertTrue(result, "Service should return true on successful save");
        verify(submitApplicationDAO, times(1)).save(mockApp);
    }

    /**
     * Test failed submission (Exception handling)
     */
    @Test
    void testSubmitApplication_Failure() {
        // Force the DAO to throw an exception (e.g., database connection down)
        when(submitApplicationDAO.save(any(LoanApplication.class))).thenThrow(new RuntimeException("DB Error"));

        boolean result = service.submitApplication(mockApp);

        assertFalse(result, "Service should return false when an exception occurs");
    }

    /**
     * Test fetching application by ID
     */
    @Test
    void testGetApplicationById() {
        when(submitApplicationDAO.findById(101)).thenReturn(Optional.of(mockApp));

        Optional<LoanApplication> result = service.getApplicationById(101);

        assertTrue(result.isPresent());
        assertEquals(101, result.get().getApplicationId());
    }

    /**
     * Test fetching by User ID
     */
    @Test
    void testGetApplicationsByUserId() {
        List<LoanApplication> apps = Arrays.asList(mockApp, new LoanApplication());
        when(submitApplicationDAO.findByCustomer_UserId(1)).thenReturn(apps);

        List<LoanApplication> result = service.getApplicationsByUserId(1);

        assertEquals(2, result.size());
        verify(submitApplicationDAO).findByCustomer_UserId(1);
    }

    /**
     * Test fetching by Customer ID (which internally calls getApplicationsByUserId)
     */
    @Test
    void testGetApplicationsByCustomerId() {
        when(submitApplicationDAO.findByCustomer_UserId(5)).thenReturn(Arrays.asList(mockApp));

        List<LoanApplication> result = service.getApplicationsByCustomerId(5);

        assertEquals(1, result.size());
        verify(submitApplicationDAO).findByCustomer_UserId(5);
    }

    /**
     * Test fetching by Status
     */
    @Test
    void testGetLoansByStatus() {
        when(submitApplicationDAO.findByStatus("APPROVED")).thenReturn(Arrays.asList(mockApp));

        List<LoanApplication> result = service.getLoansByStatus("APPROVED");

        assertNotNull(result);
        verify(submitApplicationDAO).findByStatus("APPROVED");
    }
}