package com.example.demo.service;
import com.example.demo.entity.LoanApplication;
import com.example.demo.entity.Repayment;
import java.util.List;

public interface RepaymentService {
    List<Repayment> getSuccessfulRepayments(Integer loanId);
    List<Repayment> getUpcomingSchedule(Integer loanId);
    void deleteRepayment(Integer id);
    void processPayment(Integer loanId, Double amountPaid);
    void generateInitialSchedule(LoanApplication app);
}
