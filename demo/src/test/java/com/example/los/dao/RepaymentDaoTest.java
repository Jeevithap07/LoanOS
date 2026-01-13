package com.example.los.dao;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.RepaymentManagement.Dao.RepaymentDao;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.CreditEvaluation.Service.CreditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RepaymentDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RepaymentDao repaymentDao;

    @MockitoBean
    private CreditService creditService;

    private Integer sharedLoanId;

    @BeforeEach
    void setUp() {
        // 1. Create and Persist a User with ALL required/validated fields
        User dummyUser = new User();
        dummyUser.setUserName("testUser" + System.currentTimeMillis()); // Unique username
        dummyUser.setPassword("Password123!");
        dummyUser.setEmail("test@example.com"); // Required for @Email validation
        dummyUser.setRole(User.Role.CUSTOMER);

        // Save User to the database first
        dummyUser = entityManager.persistAndFlush(dummyUser);

        // 2. Create the Parent Record (LoanApplication)
        LoanApplication loanApp = new LoanApplication();
        loanApp.setCustomer(dummyUser); // Set the persistent User object
        loanApp.setLoanAmount(new BigDecimal("50000.00"));
        loanApp.setApplicationDate(LocalDate.now());

        // Use the exact Case used in your LoanApplication Enum definition
        loanApp.setLoanType(LoanApplication.LoanType.Personal);
        loanApp.setStatus(LoanApplication.Status.PENDING);

        // Save LoanApplication to database
        loanApp = entityManager.persistAndFlush(loanApp);

        // 3. Capture the generated ID for testing
        this.sharedLoanId = loanApp.getApplicationId();
    }

    @Test
    void testFindByLoanId() {
        Repayment repayment = createRepayment(sharedLoanId, "PENDING", "ACTIVE");
        entityManager.persistAndFlush(repayment);

        List<Repayment> result = repaymentDao.findByLoanId(sharedLoanId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLoanId()).isEqualTo(sharedLoanId);
    }

    @Test
    void testFindByApplicationIdAndPaymentStatus() {
        Repayment repayment = createRepayment(sharedLoanId, "PAID", "COMPLETED");
        entityManager.persistAndFlush(repayment);

        List<Repayment> result = repaymentDao.findByApplicationIdAndPaymentStatus(sharedLoanId, "PAID");

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getPaymentStatus()).isEqualTo("PAID");
    }

    @Test
    void testFindByLoanIdAndPaymentStatus() {
        Repayment repayment = createRepayment(sharedLoanId, "FAILED", "ACTIVE");
        entityManager.persistAndFlush(repayment);

        List<Repayment> result = repaymentDao.findByLoanIdAndPaymentStatus(sharedLoanId, "FAILED");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPaymentStatus()).isEqualTo("FAILED");
    }

    @Test
    void testFindByLoanIdAndStatus() {
        Repayment repayment = createRepayment(sharedLoanId, "PAID", "VERIFIED");
        entityManager.persistAndFlush(repayment);

        List<Repayment> result = repaymentDao.findByLoanIdAndStatus(sharedLoanId, "VERIFIED");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo("VERIFIED");
    }

    // --- Helper Method ---
    private Repayment createRepayment(Integer id, String payStatus, String status) {
        Repayment r = new Repayment();
        r.setLoanId(id);
        r.setApplicationId(id);
        r.setPaymentStatus(payStatus);
        r.setStatus(status);
        r.setEmiAmount(new BigDecimal("2500.00"));
        r.setDueDate(LocalDate.now());
        return r;
    }
}