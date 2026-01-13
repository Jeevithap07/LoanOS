package com.example.los.LoanApplicationManagement.Service;

import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubmitApplicationServiceImpl implements SubmitApplicationService {

    private final SubmitApplicationDAO submitApplicationDAO;

    public SubmitApplicationServiceImpl(SubmitApplicationDAO submitApplicationDAO) {
        this.submitApplicationDAO = submitApplicationDAO;
    }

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
    public List<LoanApplication> getApplicationsByUserId(Integer userId) {
        return submitApplicationDAO.findByCustomer_UserId(userId);
    }

    // ADD THIS METHOD TO FIX THE ERROR
    @Override
    public List<LoanApplication> getApplicationsByCustomerId(Integer customerId) {
        return getApplicationsByUserId(customerId);
    }

    @Override
    public List<LoanApplication> getLoansByStatus(String status) {
        return submitApplicationDAO.findByStatus(status);
    }


}

















