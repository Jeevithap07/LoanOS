package com.example.demo.dao;

import com.example.demo.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanApplicationDao extends JpaRepository<LoanApplication, Integer> {
    // Finds all applications/loans for a specific customer
    List<LoanApplication> findByCustomerUserId(Long userId);
}