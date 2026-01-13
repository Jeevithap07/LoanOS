package com.example.los.ApprovalandDisbursement.Service;

import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;

import java.util.List;

public interface ApprovalService {
    // Inside ApprovalService.java interface
    public Loan getLoanByAppId(Integer applicationId);
    List<LoanApplication> getLoansByStatus(String status);
    Loan getLoanById(Integer id);
    void updateLoanStatus(Integer id, String status);
    List<Loan> searchLoans(String term, String status);
    public List<Loan> getAllActiveLoans();
    public void saveNewLoan(Loan loan);
    void approveApplication(Integer id);
    public void executeDisbursement(Integer applicationId);
    public void rejectApplication(Integer id);

}