package com.example.los.CreditEvaluation.Service;

import com.example.los.CreditEvaluation.Dao.CreditReportDao;
import com.example.los.CreditEvaluation.Exception.ResourceNotFoundException;
import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CreditServiceImpl implements CreditService {

    private final CreditReportDao creditReportDao;

    private final SubmitApplicationDAO loanDao;

    public CreditServiceImpl(CreditReportDao creditReportDao, SubmitApplicationDAO loanDao) {
        this.creditReportDao = creditReportDao;
        this.loanDao = loanDao;
    }

    @Override
    public CreditReport evaluateCreditScore(User user) {
        if (user == null || user.getUserId() == null) return null;
        return evaluateCreditScore(user.getUserId().intValue());
    }

    @Override
    public CreditReport evaluateCreditScore(Integer customerId) {
        // 1. Validation
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be a positive integer.");
        }

        // 2. API Communication (Simulating External Credit Bureau)
        int bureauScore = fetchExternalBureauScore(customerId);

        // 3. Logic: Check for existing applications to adjust score
        List<LoanApplication> apps = loanDao.findByCustomer_UserId(customerId);
        int finalScore = bureauScore;

        if (apps != null && !apps.isEmpty()) {
            LoanApplication latest = apps.get(apps.size() - 1);
            if (latest.getLoanType() == LoanApplication.LoanType.Home) {
                finalScore += 50; // Bonus for Home Loan types
            }
        }

        // 4. Persistence
        CreditReport.RiskLevel risk = determineRisk(finalScore);
        CreditReport report = creditReportDao.findByCustomerId(customerId);
        if (report == null) {
            report = new CreditReport();
            report.setCustomerId(customerId);
        }
        report.setCreditScore(finalScore);
        report.setRiskLevel(risk);

        return creditReportDao.save(report);
    }

    private int fetchExternalBureauScore(Integer customerId) {
        // Mocking the Credit Bureau API integration [cite: 51]
        try {

            return 650 + (customerId % 150);
        } catch (Exception e) {
            throw new RuntimeException("External Credit Bureau API is currently unreachable.");
        }
    }

    private CreditReport.RiskLevel determineRisk(int score) {
        if (score >= 750) return CreditReport.RiskLevel.LOW;
        if (score >= 600) return CreditReport.RiskLevel.MEDIUM;
        return CreditReport.RiskLevel.HIGH;
    }

    @Override
    public CreditReport getReportByUserId(Integer userId) {
        CreditReport report = creditReportDao.findByCustomerId(userId);
        if (report == null) throw new ResourceNotFoundException("No report found for user: " + userId);
        return report;
    }

    @Override
    public List<CreditReport> getAllReports() {
        return creditReportDao.findAll();
    }
}