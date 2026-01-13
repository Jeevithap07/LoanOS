package com.example.los.LoanApplicationManagement.Service;

import com.example.los.LoanApplicationManagement.Dao.UpdateApplicationDAO;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class UpdateApplicationServiceImpl implements UpdateApplicationService {

    // Final field ensures it must be initialized via constructor
    private final UpdateApplicationDAO updateApplicationDAO;

    // Constructor Injection (Implicitly Autowired by Spring)
    public UpdateApplicationServiceImpl(UpdateApplicationDAO updateApplicationDAO) {
        this.updateApplicationDAO = updateApplicationDAO;
    }

    @Override
    @Transactional
    public boolean updateRejectedApplication(Integer id, BigDecimal amount, LoanApplication.LoanType type) {
        Optional<LoanApplication> application = updateApplicationDAO.findById(id);
        if (application.isPresent()) {
            LoanApplication app = application.get();
            app.setLoanAmount(amount);
            app.setLoanType(type);
            app.setStatus(LoanApplication.Status.PENDING);

            // FIX: Update date to the current date on resubmission
            app.setApplicationDate(java.time.LocalDate.now());

            updateApplicationDAO.save(app);
            return true;
        }
        return false;
    }
    @Override
    public List<LoanApplication> getRejectedApplicationsByUserId(Integer userId) {
        return updateApplicationDAO.findByUserIdAndStatus(userId, LoanApplication.Status.REJECTED);
    }
}