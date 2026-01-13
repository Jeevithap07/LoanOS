package com.example.los.CreditEvaluation.Service;

import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import java.util.List;

public interface CreditService {
    // Standard version for re-evaluation logic
    CreditReport evaluateCreditScore(Integer customerId);

    // FIX: Method for the Test Case to prevent type mismatch
    CreditReport evaluateCreditScore(User user);

    // FIX: Method for the Controller to handle session Long IDs
    CreditReport getReportByUserId(Integer userId);

    List<CreditReport> getAllReports();
}