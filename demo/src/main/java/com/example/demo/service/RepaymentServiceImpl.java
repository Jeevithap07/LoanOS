package com.example.demo.service;

import com.example.demo.dao.RepaymentDao;
import com.example.demo.entity.LoanApplication;
import com.example.demo.entity.Repayment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import java.util.UUID;
import java.math.RoundingMode;

@Service
public class RepaymentServiceImpl implements RepaymentService {

    @Autowired
    private RepaymentDao repaymentDao;

    @Override
    public List<Repayment> getSuccessfulRepayments(Integer loanId) {
        // Fetch only the records marked as PAID or SUCCESS
        return repaymentDao.findByLoanIdAndPaymentStatus(loanId, "PAID");
    }
    public List<Repayment> getUpcomingSchedule(Integer loanId) {
        // Ensure this query is: SELECT * FROM repayments WHERE loan_id = ? AND status = 'PENDING'
        return repaymentDao.findByLoanIdAndPaymentStatus(loanId, "PENDING");
    }
    @Override
    public void processPayment(Integer loanId, Double amountPaid) {
        List<Repayment> pendingRecords = repaymentDao.findByLoanIdAndPaymentStatus(loanId, "PENDING");

        if (!pendingRecords.isEmpty()) {
            Repayment record = pendingRecords.get(0);

            // 1. Fix the BigDecimal error
            record.setEmiAmount(BigDecimal.valueOf(amountPaid));

            // 2. Move from Schedule to History
            record.setPaymentStatus("PAID");

            // 3. Fill the NULL columns you showed in your MySQL output
            record.setActualPaymentDate(LocalDate.now()); // Sets today's date
            record.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            record.setPaymentMode("ONLINE"); // Or pass this as a parameter from Controller

            repaymentDao.save(record);
        }
    }

    @Override
    public void deleteRepayment(Integer id) {
        repaymentDao.deleteById(id);
    }
    @Override
    public void generateInitialSchedule(LoanApplication app) {
        BigDecimal totalAmount = app.getLoanAmount();

        // Divide the total loan amount by 12 installments
        // Scale 2: Two decimal places (e.g., 100.50)
        // RoundingMode.HALF_UP: Standard rounding (0.5 and up goes to the next number)
        BigDecimal monthlyEmi = totalAmount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

        for (int i = 1; i <= 12; i++) {
            Repayment emi = new Repayment();

            // 1. Link the record to the actual application object
            emi.setLoanApplication(app);

            // 2. Set the calculated amount
            emi.setEmiAmount(monthlyEmi);

            // 3. Set the status and due dates (incrementing by month)
            emi.setPaymentStatus("PENDING");
            emi.setDueDate(LocalDate.now().plusMonths(i));

            // 4. Save to the database via DAO
            repaymentDao.save(emi);
        }
    }
}