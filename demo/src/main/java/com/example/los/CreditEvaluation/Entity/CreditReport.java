package com.example.los.CreditEvaluation.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CreditReport")
public class CreditReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reportId;

    @Column(name = "customerId")
    private Integer customerId;

    private Integer creditScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "riskLevel", columnDefinition = "ENUM('LOW','MEDIUM','HIGH')")
    private RiskLevel riskLevel;

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }

}

