package com.example.los.service;

import com.example.los.LoanApplicationManagement.Dao.UpdateApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.LoanApplicationManagement.Service.UpdateApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
public class UpdateApplicationServiceImplTest {

    @Mock
    private UpdateApplicationDAO updateApplicationDAO;

    @InjectMocks
    private UpdateApplicationServiceImpl service;

    private LoanApplication mockApp;

    @BeforeEach
    void setUp() {
        mockApp = new LoanApplication();
        mockApp.setApplicationId(101);
        mockApp.setStatus(LoanApplication.Status.REJECTED);
        mockApp.setLoanAmount(new BigDecimal("1000.00"));
        mockApp.setApplicationDate(LocalDate.now().minusDays(10)); // Set an old date
    }

    /**
     * Test Case: Successful update of a rejected application.
     * Checks: Status reset to PENDING, Date updated to Today, and Save called.
     */
    @Test
    void testUpdateRejectedApplication_Success() {
        // Arrange
        Integer appId = 101;
        BigDecimal newAmount = new BigDecimal("5000.00");
        LoanApplication.LoanType newType = LoanApplication.LoanType.Personal;

        when(updateApplicationDAO.findById(appId)).thenReturn(Optional.of(mockApp));

        // Act
        boolean result = service.updateRejectedApplication(appId, newAmount, newType);

        // Assert
        assertTrue(result);
        assertEquals(LoanApplication.Status.PENDING, mockApp.getStatus());
        assertEquals(newAmount, mockApp.getLoanAmount());
        assertEquals(newType, mockApp.getLoanType());
        assertEquals(LocalDate.now(), mockApp.getApplicationDate()); // Verify date fix

        verify(updateApplicationDAO).save(mockApp);
    }

    /**
     * Test Case: Update fails because application ID does not exist.
     */
    @Test
    void testUpdateRejectedApplication_NotFound() {
        // Arrange
        when(updateApplicationDAO.findById(999)).thenReturn(Optional.empty());

        // Act
        boolean result = service.updateRejectedApplication(999, new BigDecimal("2000"), LoanApplication.LoanType.Home);

        // Assert
        assertFalse(result);
        verify(updateApplicationDAO, never()).save(any());
    }

    /**
     * Test Case: Fetching all rejected applications for a user.
     */
    @Test
    void testGetRejectedApplicationsByUserId() {
        // Arrange
        Integer userId = 1;
        List<LoanApplication> expectedApps = Arrays.asList(mockApp);
        when(updateApplicationDAO.findByUserIdAndStatus(userId, LoanApplication.Status.REJECTED))
                .thenReturn(expectedApps);

        // Act
        List<LoanApplication> actualApps = service.getRejectedApplicationsByUserId(userId);

        // Assert
        assertNotNull(actualApps);
        assertEquals(1, actualApps.size());
        verify(updateApplicationDAO).findByUserIdAndStatus(userId, LoanApplication.Status.REJECTED);
    }
}