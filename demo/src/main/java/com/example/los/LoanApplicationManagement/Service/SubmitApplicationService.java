package com.example.los.LoanApplicationManagement.Service;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface SubmitApplicationService {
    boolean submitApplication(LoanApplication loanApplication);
    Optional<LoanApplication> getApplicationById(Integer applicationId);

    List<LoanApplication> getApplicationsByUserId(Integer userId);

    List<LoanApplication> getLoansByStatus(String status);
    List<LoanApplication> getApplicationsByCustomerId(Integer customerId);
}
