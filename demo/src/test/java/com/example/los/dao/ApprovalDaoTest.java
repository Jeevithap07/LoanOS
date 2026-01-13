package com.example.los.dao;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.CreditEvaluation.Service.CreditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean; // New import for 3.4.0+
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.main.allow-bean-definition-overriding=true"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ApprovalDaoTest {

    @Autowired
    private ApprovalDao approvalDao;

    /**
     * Replaces @MockBean. This satisfies the dependency for 'initDatabase'
     * in your LosApplication class without using deprecated code.
     */
    @MockitoBean
    private CreditService creditService;
    @Autowired
    private jakarta.persistence.EntityManager entityManager; // Inject this

    @Test
    @Transactional
    void testApproveLoan() {
        // 1. Arrange
        Loan loan = new Loan();
        loan.setApplicationId(2003);
        loan.setLoanStatus(Loan.LoanStatus.ACTIVE);
        approvalDao.save(loan);

        // Ensure it's saved to the DB before the update query runs
        entityManager.flush();

        // 2. Act
        int rows = approvalDao.approveLoan(2003, Loan.LoanStatus.CLOSED);

        // IMPORTANT: Clear the cache so findByApplicationId hits the DB again
        entityManager.clear();

        // 3. Assert
        Loan updated = approvalDao.findByApplicationId(2003);
        assertThat(rows).isEqualTo(1);
        assertThat(updated.getLoanStatus()).isEqualTo(Loan.LoanStatus.CLOSED);
    }

    @Test
    @Transactional
    void testSaveAndFindByApplicationId() {
        Loan loan = new Loan();
        loan.setApplicationId(2001);
        loan.setApprovedAmount(new BigDecimal("7500.00"));
        loan.setLoanStatus(Loan.LoanStatus.ACTIVE);
        approvalDao.save(loan);

        Loan found = approvalDao.findByApplicationId(2001);
        assertThat(found).isNotNull();
        assertThat(found.getApplicationId()).isEqualTo(2001);
    }

    @Test
    @Transactional
    void testFindByLoanStatus() {
        Loan loan = new Loan();
        loan.setApplicationId(2002);
        loan.setLoanStatus(Loan.LoanStatus.CLOSED);
        approvalDao.save(loan);

        List<Loan> results = approvalDao.findByLoanStatus(Loan.LoanStatus.CLOSED);
        assertThat(results).anyMatch(l -> l.getApplicationId().equals(2002));
    }
}