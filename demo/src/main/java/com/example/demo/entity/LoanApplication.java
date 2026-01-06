package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "LoanApplication")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="Application_ID")
    private Integer applicationId;

    // The Foreign Key Definition
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Customer_Id", referencedColumnName = "UserId", nullable = false)
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(name="Loan_Type",columnDefinition = "ENUM('Home','Personal','Vehicle')")
    private LoanType loanType;

    @Column(name="Loan_Amount")
    private BigDecimal loanAmount;

    private LocalDate applicationDate;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('PENDING','APPROVED','REJECTED')")
    private Status status;

    // Enums
    public enum LoanType {
        Home, Personal, Vehicle
    }

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    // Default Constructor
    public LoanApplication() {}

    // Getters and Setters
    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }

    public BigDecimal getLoanAmount() { return loanAmount; }
    public void setLoanAmount(BigDecimal loanAmount) { this.loanAmount = loanAmount; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}