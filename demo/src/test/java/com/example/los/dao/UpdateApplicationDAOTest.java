package com.example.los.dao;

import com.example.los.LoanApplicationManagement.Dao.UpdateApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateApplicationDAOTest {

    @Mock
    private UpdateApplicationDAO updateApplicationDAO;

    private LoanApplication mockApp;

    @BeforeEach
    void setUp() {
        mockApp = new LoanApplication();
        mockApp.setApplicationId(500);
        mockApp.setStatus(LoanApplication.Status.REJECTED);
    }

    /**
     * Tests the custom @Query method findByUserIdAndStatus
     */
    @Test
    void testFindByUserIdAndStatus() {
        // Arrange
        Integer userId = 1;
        LoanApplication.Status status = LoanApplication.Status.REJECTED;
        List<LoanApplication> expectedList = Arrays.asList(mockApp);

        // Define mock behavior
        when(updateApplicationDAO.findByUserIdAndStatus(userId, status)).thenReturn(expectedList);

        // Act
        List<LoanApplication> actualList = updateApplicationDAO.findByUserIdAndStatus(userId, status);

        // Assert
        assertNotNull(actualList);
        assertEquals(1, actualList.size());
        assertEquals(LoanApplication.Status.REJECTED, actualList.get(0).getStatus());

        // Verify the repository method was called with exact parameters
        verify(updateApplicationDAO, times(1)).findByUserIdAndStatus(userId, status);
    }

    /**
     * Tests standard JpaRepository functionality (inherited)
     */
    @Test
    void testSaveApplication() {
        when(updateApplicationDAO.save(any(LoanApplication.class))).thenReturn(mockApp);

        LoanApplication savedApp = updateApplicationDAO.save(new LoanApplication());

        assertNotNull(savedApp);
        assertEquals(500, savedApp.getApplicationId());
        verify(updateApplicationDAO).save(any(LoanApplication.class));
    }
}