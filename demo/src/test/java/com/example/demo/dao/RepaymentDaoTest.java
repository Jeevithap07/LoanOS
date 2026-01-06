package com.example.demo.dao;

import com.example.demo.entity.Repayment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RepaymentDaoTest {

    @Mock
    private RepaymentDao repaymentDao;

    @Test
    void testFindByLoanIdAndPaymentStatus() {
        // 1. Arrange: Create mock data
        Repayment mockRepayment = new Repayment();
        mockRepayment.setLoanId(101);
        mockRepayment.setPaymentStatus("PAID");

        List<Repayment> mockList = Arrays.asList(mockRepayment);

        // 2. Set up the mock behavior
        when(repaymentDao.findByLoanIdAndPaymentStatus(101, "PAID")).thenReturn(mockList);

        // 3. Act: Call the method on the mock
        List<Repayment> result = repaymentDao.findByLoanIdAndPaymentStatus(101, "PAID");

        // 4. Assert: Verify the result
        assertEquals(1, result.size());
        assertEquals("PAID", result.get(0).getPaymentStatus());
        assertEquals(101, result.get(0).getLoanId());
    }
}