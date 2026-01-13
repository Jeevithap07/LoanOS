package com.example.los.LoanApplicationManagement.Dao;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmitApplicationDAO extends JpaRepository<LoanApplication, Integer> {

    /**
     * Finds a loan by its Primary Key.
     */
    Optional<LoanApplication> findById(Integer applicationId);

    /**
     * Fetches all loan applications belonging to a specific customer.
     * We use @Query because the User entity uses 'userId' instead of 'id'.
     */
    @Query("SELECT l FROM LoanApplication l WHERE l.customer.userId = :userId")
    List<LoanApplication> findByCustomer_UserId(@Param("userId") Integer userId);

    /**
     * Standard JPA method to find loans by status string.
     */
    List<LoanApplication> findByStatus(String status);

    /**
     * Native SQL version of status fetch.
     */
    @Query(value = "SELECT * FROM LoanApplication WHERE status = :status", nativeQuery = true)
    List<LoanApplication> findByStatusNative(@Param("status") String status);

    /**
     * Updates status to APPROVED using JPQL.
     */
    @Modifying
    @Transactional
    @Query("UPDATE LoanApplication l SET l.status = com.example.los.LoanApplicationManagement.Entity.LoanApplication$Status.APPROVED WHERE l.applicationId = :id")
    void markAsApproved(@Param("id") Integer id);

    /**
     * Updates status to REJECTED using Native SQL.
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE LoanApplication SET status = 'REJECTED' WHERE application_id = :id", nativeQuery = true)
    void markAsClosed(@Param("id") Integer id);

    /**
     * Generic status update using Native SQL.
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE LoanApplication SET status = :status WHERE application_id = :id", nativeQuery = true)
    void updateStatus(@Param("id") Integer id, @Param("status") String status);

    /**
     * Fetches only active loans.
     */
    @Query(value = "SELECT * FROM LoanApplication WHERE status = 'ACTIVE'", nativeQuery = true)
    List<LoanApplication> findActiveLoans();
}