package com.example.los.LoanApplicationManagement.Service;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;

import java.math.BigDecimal;
import java.util.List;

public interface UpdateApplicationService {
    /**
     * Updates loan amount and type only if the current status is REJECTED.
     * Resets status to PENDING after update.
     */
    public boolean updateRejectedApplication(Integer id, BigDecimal amount, LoanApplication.LoanType type);
    List<LoanApplication> getRejectedApplicationsByUserId(Integer userId);
}