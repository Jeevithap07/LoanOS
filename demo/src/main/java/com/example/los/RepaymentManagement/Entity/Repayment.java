package com.example.los.RepaymentManagement.Entity;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Repayment")
public class Repayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer repaymentId;

    @Column(name = "LoanId")
    private Integer loanId; // Used for simple queries
    private Integer applicationId;

    @ManyToOne
    @JoinColumn(name = "LoanId", referencedColumnName = "Application_ID", insertable = false, updatable = false)
    private LoanApplication loanApplication;

    private BigDecimal emiAmount;
    private LocalDate dueDate;
    private String paymentStatus;
    private LocalDate actualPaymentDate;
    private String transactionId;
    private String paymentMode;
    private String status;

}