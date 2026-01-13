package com.example.los.CreditEvaluation.Dao;

import com.example.los.CreditEvaluation.Entity.CreditReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CreditReportDao extends JpaRepository<CreditReport, Integer> {
    // Finds the report by the customerId column in the CreditReport table
    CreditReport findByCustomerId(Integer customerId);
}