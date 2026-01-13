package com.example.los.LoanApplicationManagement.Dao;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UpdateApplicationDAO extends JpaRepository<LoanApplication, Integer> {

    @Query("SELECT l FROM LoanApplication l WHERE l.customer.userId = :userId AND l.status = :status")
    List<LoanApplication> findByUserIdAndStatus(@Param("userId") Integer userId,
                                                @Param("status") LoanApplication.Status status);
}