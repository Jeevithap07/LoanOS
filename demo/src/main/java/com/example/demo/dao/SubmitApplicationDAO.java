package com.example.demo.dao;

import com.example.demo.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmitApplicationDAO extends JpaRepository<LoanApplication,Integer> {
    Optional<LoanApplication> findById(Integer applicationId);
    List<LoanApplication> findByCustomer_UserId(Long userId);
}
