package com.example.los.ApprovalandDisbursement.Dao;

import com.example.los.ApprovalandDisbursement.Entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ApprovalDao extends JpaRepository<Loan, Integer> {

    List<Loan> findByLoanStatus(Loan.LoanStatus status);
    Loan findByApplicationId(Integer applicationId);

    @Transactional
    @Modifying
    // FIX: Using :status parameter instead of the long hardcoded path
    @Query("UPDATE Loan l SET l.loanStatus = :status WHERE l.applicationId = :id")
    int approveLoan(@Param("id") Integer id, @Param("status") Loan.LoanStatus status);
}