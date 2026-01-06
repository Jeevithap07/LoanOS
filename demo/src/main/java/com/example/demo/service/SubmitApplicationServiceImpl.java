package com.example.demo.service;

import com.example.demo.dao.SubmitApplicationDAO;
import com.example.demo.entity.LoanApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubmitApplicationServiceImpl implements SubmitApplicationService {
    @Autowired
    SubmitApplicationDAO submitApplicationDAO;
    @Override
    public boolean submitApplication(LoanApplication loanApplication) {
        try {
            submitApplicationDAO.save(loanApplication);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Optional<LoanApplication> getApplicationById(Integer ApplicationId) {
        return submitApplicationDAO.findById(ApplicationId);
    }

    @Override
    public List<LoanApplication> getApplicationsByUserId(Long userId) {
        return submitApplicationDAO.findByCustomer_UserId(userId);
    }
}
