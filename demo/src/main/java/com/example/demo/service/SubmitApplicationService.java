package com.example.demo.service;

import com.example.demo.entity.LoanApplication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface SubmitApplicationService {
    public boolean submitApplication(LoanApplication loanApplication);
    Optional<LoanApplication> getApplicationById(Integer ApplicationId);
    List<LoanApplication> getApplicationsByUserId(Long userId);
}
