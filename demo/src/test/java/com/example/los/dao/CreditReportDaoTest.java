package com.example.los.dao;

import com.example.los.CreditEvaluation.Dao.CreditReportDao;
import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.UserAuthenticatioandAuthorization.Dao.RegisterDAO; // Using your existing DAO
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CreditReportDaoTest {

    @Autowired
    private CreditReportDao creditReportDao;

    @Autowired
    private RegisterDAO registerDAO; // Injected your existing RegisterDAO

    @Test
    void testSaveAndFindByCustomerId() {
        // 1. Arrange: Create a User and save it to generate a real ID
        User user = new User();
        user.setUserName("testUser_" + System.currentTimeMillis());
        user.setPassword("securePass");
        user.setEmail("test@bank.com");
        user.setRole(User.Role.CUSTOMER);

        // Save using RegisterDAO
        User savedUser = registerDAO.save(user);
        Integer customerId = savedUser.getUserId();

        // 2. Arrange: Create Credit Report for this user
        CreditReport report = new CreditReport();
        report.setCustomerId(customerId);
        report.setCreditScore(750);
        report.setRiskLevel(CreditReport.RiskLevel.LOW);

        // 3. Act
        creditReportDao.save(report);
        CreditReport found = creditReportDao.findByCustomerId(customerId);

        // 4. Assert
        assertNotNull(found, "Report should be found in the database");
        assertEquals(750, found.getCreditScore());
        assertEquals(customerId, found.getCustomerId());
        assertEquals(CreditReport.RiskLevel.LOW, found.getRiskLevel());
    }
}