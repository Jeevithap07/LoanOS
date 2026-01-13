package com.example.los.RepaymentManagement.Dao;

import com.example.los.RepaymentManagement.Entity.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepaymentDao extends JpaRepository<Repayment, Integer> {

    List<Repayment> findByLoanId(Integer loanId);
    // Find history where status is PAID/SUCCESS for a specific loan
    List<Repayment> findByApplicationIdAndPaymentStatus(Integer applicationId, String status);
    List<Repayment> findByLoanIdAndPaymentStatus(Integer loanId, String status);
    List<Repayment> findByLoanIdAndStatus(Integer loanId, String status);

}