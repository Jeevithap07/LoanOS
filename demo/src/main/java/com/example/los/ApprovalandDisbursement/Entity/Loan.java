package com.example.los.ApprovalandDisbursement.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Loan") // Matches CREATE TABLE Loan
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loanId") // Matches loanId INT PRIMARY KEY
    private Integer loanId;

    @Column(name = "applicationId") // For the Foreign Key reference
    private Integer applicationId;

    @Column(name = "approvedAmount") // Matches approvedAmount DECIMAL(15,2)
    private BigDecimal approvedAmount;

    @Column(name = "disbursementDate") // Matches disbursementDate DATE
    private LocalDate disbursementDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "loanStatus") // Matches ENUM('ACTIVE','CLOSED')
    private LoanStatus loanStatus;

    public enum LoanStatus {
        ACTIVE, CLOSED
    }


}