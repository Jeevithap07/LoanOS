package com.example.los.LoanApplicationManagement.Entity;

import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*; // Import this
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "LoanApplication")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Application_ID")
    private Integer applicationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Customer_Id", referencedColumnName = "UserId", nullable = false)
    @NotNull(message = "Customer cannot be null") // Validation
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "Loan_Type", columnDefinition = "ENUM('Home','Personal','Vehicle')")
    @NotNull(message = "Loan type is required") // Validation
    private LoanType loanType;

    @Column(name = "Loan_Amount")
    @NotNull(message = "Amount is required") // Validation
    @DecimalMin(value = "1.0", message = "Loan amount must be at least 1") // Validation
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
        PENDING, APPROVED, REJECTED, CLOSED
    }

}