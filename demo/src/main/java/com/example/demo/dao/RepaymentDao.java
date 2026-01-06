package com.example.demo.dao;

import com.example.demo.entity.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepaymentDao extends JpaRepository<Repayment, Integer> {

    List<Repayment> findByLoanId(Integer loanId);
    // Find history where status is PAID/SUCCESS for a specific loan
    List<Repayment> findByLoanIdAndPaymentStatus(Integer loanId, String status);

}