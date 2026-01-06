package com.example.demo.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "emi_schedules")
public class EMISchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long emiId;

    private Date dueDate;
    private Double emiAmount;
    private String paymentStatus;

    @ManyToOne
    @JoinColumn(name = "application_id") // This matches the ID in LoanApplication
    private LoanApplication loanApplication; // This "loan" variable name must match "mappedBy" in Loan class

    // Getters and Setters...
}