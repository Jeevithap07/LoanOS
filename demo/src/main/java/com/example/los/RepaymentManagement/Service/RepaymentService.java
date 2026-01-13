package com.example.los.RepaymentManagement.Service;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.RepaymentManagement.Entity.Repayment;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

public interface RepaymentService {
    List<Repayment> getUpcomingSchedule(Integer loanId);
    void deleteRepayment(Integer id);
    void scheduleEMI(Loan loan);
    void makeRepayment(Integer repaymentId, String mode);
    List<Repayment> getRepaymentHistory(Integer loanId);
    void generatePdfSummary(List<Repayment> payments, HttpServletResponse response) throws IOException;
    // Add this to your RepaymentService interface
    void generateInitialSchedule(Loan loan);
    //public void executeDisbursement(Integer loanId);
    List<Repayment> getUpcomingScheduleByAppId(Integer applicationId);
    boolean isLoanFullyPaid(Integer applicationId);

}
