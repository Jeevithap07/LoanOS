package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.entity.Repayment;
import com.example.demo.service.RepaymentService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;
import java.time.LocalDate;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepaymentControllerTest {

    @Mock
    private RepaymentService repaymentService;
    @Mock
    private HttpSession session;
    @Mock
    private Model model;
    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private RepaymentController repaymentController;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
    }

    // --- 1. Dashboard Test ---
    @Test
    void testGoToDashboard_LoggedIn() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        String view = repaymentController.goToDashboard(session);
        assertEquals("dashboard", view);
    }

    // --- 2. Process Payment Test ---
    @Test
    void testProcessPayment_Success() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);

        String view = repaymentController.processPayment(1, 1500.0, "UPI", session, model);

        verify(repaymentService).processPayment(1, 1500.0);
        verify(model).addAttribute(eq("amountPaid"), eq(1500.0));
        assertEquals("paymentconfirmation", view);
    }

    // --- 3. View Schedule Test ---
    @Test
    void testViewSchedule() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        List<Repayment> mockSchedule = Arrays.asList(new Repayment());
        when(repaymentService.getUpcomingSchedule(1)).thenReturn(mockSchedule);

        String view = repaymentController.viewSchedule(1, session, model);

        verify(model).addAttribute("scheduleList", mockSchedule);
        assertEquals("emischedule", view);
    }

    // --- 4. View History Test ---
    @Test
    void testViewHistory() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        List<Repayment> mockHistory = Arrays.asList(new Repayment());
        when(repaymentService.getSuccessfulRepayments(1)).thenReturn(mockHistory);

        String view = repaymentController.viewHistory(1, session, model);

        verify(model).addAttribute("historyList", mockHistory);
        assertEquals("repaymenthistory", view);
    }

    // --- 5. Quick Pay Form Logic (Branch Testing) ---
    @Test
    void testShowQuickPayForm_NoPending() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        when(repaymentService.getUpcomingSchedule(1)).thenReturn(new ArrayList<>()); // Empty

        String view = repaymentController.showQuickPayForm(1, session, model);

        assertEquals("nopendingemis", view);
    }


    @Test
    void testShowQuickPayForm_WithPending() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        Repayment r = new Repayment();

        // Fix: Use BigDecimal.valueOf if your entity uses BigDecimal
        r.setEmiAmount(BigDecimal.valueOf(2000.0));

        when(repaymentService.getUpcomingSchedule(1)).thenReturn(Arrays.asList(r));

        String view = repaymentController.showQuickPayForm(1, session, model);

        // Verify against BigDecimal if that's what the model receives
        verify(model).addAttribute(eq("emiAmount"), any());
        assertEquals("quickpay", view);
    }

    @Test
    void testDownloadSummary_WithSelection() throws IOException {
        // Corrected Arrays.asList syntax
        List<Integer> selectedIds = Arrays.asList(101);

        Repayment r = new Repayment();
        r.setRepaymentId(101);
        r.setEmiAmount(BigDecimal.valueOf(5000.0));

        // FIX: Convert String to LocalDate
        r.setActualPaymentDate(LocalDate.parse("2025-12-30"));

        r.setTransactionId("TXN123");
        r.setPaymentStatus("PAID");

        when(repaymentService.getSuccessfulRepayments(1)).thenReturn(Arrays.asList(r));

        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        repaymentController.downloadSummary(1, selectedIds, response);

        verify(response).setContentType("text/csv");
        String result = stringWriter.toString();
        // Check if the ID 101 is present in the CSV output
        assert(result.contains("101"));
    }
    // --- 7. Help Desk Test ---
    @Test
    void testShowHelpDesk() {
        when(session.getAttribute("loggedInUser")).thenReturn(mockUser);
        String view = repaymentController.showHelpDesk(session);
        assertEquals("helpdesk", view);
    }

    // --- 8. Security Redirect Test (Generic) ---
    @Test
    void testRedirectsToLoginWhenNoSession() {
        when(session.getAttribute("loggedInUser")).thenReturn(null);
        String view = repaymentController.goToDashboard(session);
        assertEquals("redirect:/login", view);
    }
}