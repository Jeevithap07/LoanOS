package com.example.los.ApprovalandDisbursement.Service;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.LoanApplicationManagement.Dao.SubmitApplicationDAO;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.RepaymentManagement.Service.RepaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApprovalServiceImpl implements ApprovalService {


    private final ApprovalDao approvalDao;


    private final SubmitApplicationDAO submitApplicationDAO;


    private final RepaymentService repaymentService;

    public ApprovalServiceImpl(ApprovalDao approvalDao, SubmitApplicationDAO submitApplicationDAO, RepaymentService repaymentService) {
        this.approvalDao = approvalDao;
        this.submitApplicationDAO = submitApplicationDAO;
        this.repaymentService = repaymentService;
    }

    @Override
    @Transactional
    public void approveApplication(Integer id) {
        LoanApplication app = submitApplicationDAO.findById(id).orElseThrow();
        submitApplicationDAO.markAsApproved(id);

        Loan newLoan = new Loan();
        newLoan.setApplicationId(app.getApplicationId());
        newLoan.setApprovedAmount(app.getLoanAmount());
        newLoan.setLoanStatus(Loan.LoanStatus.ACTIVE);

        // CHANGE: Leave disbursementDate as NULL for now
        newLoan.setDisbursementDate(null);

        approvalDao.save(newLoan);
    }

    @Override
    public Loan getLoanById(Integer id) {
        return approvalDao.findById(id).orElse(null);
    }

    // 3. Process Status Update (Used by the Process Decision / Update Status logic)
    @Override
    @Transactional
    public void updateLoanStatus(Integer id, String status) {
        approvalDao.findById(id).ifPresent(loan -> {
            loan.setLoanStatus(Loan.LoanStatus.valueOf(status.toUpperCase()));
            approvalDao.save(loan);
        });
    }

    // 4. Advanced Search (Filtering the Loan table)
    @Override
    public List<Loan> searchLoans(String term, String status) {
        return approvalDao.findAll().stream()
                .filter(l -> (term == null || term.isEmpty() ||
                        l.getApplicationId().toString().contains(term) ||
                        l.getLoanId().toString().contains(term)))
                .filter(l -> (status == null || status.equals("ALL") ||
                        l.getLoanStatus().name().equalsIgnoreCase(status)))
                .collect(Collectors.toList());
    }

    // 5. Existing methods from your snippet
    @Override
    public List<Loan> getAllActiveLoans() {
        return approvalDao.findByLoanStatus(Loan.LoanStatus.ACTIVE);
    }

    @Override
    @Transactional
    public void saveNewLoan(Loan loan) {
        approvalDao.save(loan);
    }
    @Override
    public List<LoanApplication> getLoansByStatus(String status) {
        // If the controller asks for "ACTIVE", fetch APPROVED apps for the workdesk
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return submitApplicationDAO.findByStatusNative("APPROVED");
        }
        // This will now correctly fetch "REJECTED" apps for your rejectionsLayout
        return submitApplicationDAO.findByStatusNative(status.toUpperCase());
    }

    @Override
    @Transactional
    public void executeDisbursement(Integer loanId) {
        // 1. Fetch the existing loan record
        Loan loan = approvalDao.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        // 2. Setting this date "marks" it as disbursed
        loan.setDisbursementDate(LocalDate.now());
        approvalDao.save(loan);

        // 3. CRITICAL MISSING PIECE: Actually create the 12 EMI rows
        // This calls your RepaymentServiceImpl.generateInitialSchedule
        repaymentService.generateInitialSchedule(loan);
    }
    @Override
    @Transactional
    public void rejectApplication(Integer id) {
        if (!submitApplicationDAO.existsById(id)) {
            throw new RuntimeException("Application ID " + id + " not found");
        }
        // This calls the query that sets status to 'REJECTED'
        submitApplicationDAO.markAsClosed(id);
    }
    @Override
    public Loan getLoanByAppId(Integer applicationId) {
        // This calls the repo method to find the loan associated with the app
        return approvalDao.findByApplicationId(applicationId);
    }
}