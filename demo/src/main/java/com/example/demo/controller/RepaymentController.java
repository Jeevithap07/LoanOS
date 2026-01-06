package com.example.demo.controller;

import com.example.demo.dao.LoanApplicationDao;
import com.example.demo.dao.RepaymentDao;
import com.example.demo.entity.LoanApplication;
import com.example.demo.entity.Repayment;
import com.example.demo.entity.User;
import com.example.demo.service.RepaymentService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class RepaymentController {

    @Autowired
    private RepaymentService repaymentService;
    @Autowired
    private RepaymentDao repaymentDao; // Added to fix 'repaymentDao' error

    @Autowired
    private LoanApplicationDao loanApplicationDao;
    // In RepaymentController.java
    @GetMapping("/api/repayment-dashboard") // Change this from /api/dashboard
    public String goToDashboard(HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        return "dashboard";
    }

    // Processes the payment and redirects to confirmation
    @PostMapping("/api/loan/processPayment")
    public String processPayment(@RequestParam("loanId") Integer loanId,
                                 @RequestParam("paidAmount") Double paidAmount,
                                 @RequestParam("paymentMode") String paymentMode,
                                 HttpSession session,
                                 Model model) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        // NEW: Call the service to update the record in the database
        repaymentService.processPayment(loanId, paidAmount);

        model.addAttribute("loanId", loanId);
        model.addAttribute("amountPaid", paidAmount); // Passes user-entered amount to confirmation
        model.addAttribute("transactionId", "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return "paymentconfirmation";
    }
    // Change "viewSchedule" to "schedule" to match your browser link
    // Mapping both to prevent 404
    @GetMapping({"/api/loan/viewSchedule", "/api/loan/schedule"})
    public String viewSchedule(@RequestParam("loanId") Integer loanId,
                               HttpSession session, Model model) {

        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        // FETCH ALL: This is key for showing remaining EMIs
        List<Repayment> schedule = repaymentService.getUpcomingSchedule(loanId);

        model.addAttribute("scheduleList", schedule);
        model.addAttribute("currentLoanId", loanId);
        return "emischedule";
    }

    @GetMapping("/api/loan/history")
    public String viewHistory(@RequestParam(value = "loanId", defaultValue = "1") Integer loanId,
                              HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";
        List<Repayment> history = repaymentService.getSuccessfulRepayments(loanId);
        model.addAttribute("historyList", (history != null) ? history : new ArrayList<>());
        model.addAttribute("currentLoanId", loanId);
        return "repaymenthistory";
    }
    @GetMapping("/api/loan/paymentForm")
    public String showPaymentForm(@RequestParam("loanId") Integer loanId,
                                  @RequestParam("amount") Double amount,
                                  Model model,
                                  HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        model.addAttribute("loanId", loanId);
        model.addAttribute("emiAmount", amount); // This passes the specific EMI value to the form
        return "paymentform";
    }
    @GetMapping("/api/loan/quickPayForm")
    public String showQuickPayForm(@RequestParam(value = "loanId", defaultValue = "1") Integer loanId, HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        // 1. Check if there are any pending EMIs
        List<Repayment> pendingList = repaymentService.getUpcomingSchedule(loanId);

        if (pendingList == null || pendingList.isEmpty()) {
            // 2. If no pending EMIs, show the "No Pending" info page
            model.addAttribute("loanId", loanId);
            return "nopendingemis";
        }

        // 3. If there are pending EMIs, proceed to the form
        model.addAttribute("loanId", loanId);
        // Optionally pre-fill with the first pending amount
        model.addAttribute("emiAmount", pendingList.get(0).getEmiAmount());
        return "quickpay";
    }

    // 2. Process the actual download for SELECTED IDs
    @PostMapping("/api/loan/downloadSummary")
    public void downloadSummary(@RequestParam("loanId") Integer loanId,
                                @RequestParam(value = "selectedIds", required = false) List<Integer> selectedIds,
                                HttpServletResponse response) throws IOException {

        if (selectedIds == null || selectedIds.isEmpty()) {
            response.sendRedirect("/api/loan/downloadPage?loanId=" + loanId);
            return;
        }

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=Loan_" + loanId + "_Repayments.csv");

        PrintWriter writer = response.getWriter();
        writer.println("Transaction ID,Date Paid,Amount,Status");

        // Fix: Fetch ONLY the repayments for this specific Loan ID
        List<Repayment> history = repaymentService.getSuccessfulRepayments(loanId);

        for (Repayment record : history) {
            // Only print if the record ID is in the list of checkboxes the user clicked
            if (selectedIds.contains(record.getRepaymentId())) {
                writer.printf("%s,%s,%.2f,%s%n",
                        record.getTransactionId(),
                        record.getActualPaymentDate(),
                        record.getEmiAmount(),
                        record.getPaymentStatus());
            }
        }
        writer.flush();
        writer.close();
    }
    @GetMapping("/api/support/help")
    public String showHelpDesk(HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        return "helpdesk"; // Returns helpdesk.jsp
    }
    @GetMapping("/api/loan/downloadPage")
    public String showDownloadPage(@RequestParam("loanId") Integer loanId, Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        // IMPORTANT: Ensure your service method is findByLoanIdAndPaymentStatus
        // This stops "unrelated" records from other loans from showing up.
        List<Repayment> history = repaymentService.getSuccessfulRepayments(loanId);

        model.addAttribute("historyList", (history != null) ? history : new ArrayList<>());
        model.addAttribute("loanId", loanId);

        return "downloadsummary";
    }
    // STEP 1: Show all loans
    @GetMapping("/myLoans")
    public ModelAndView showMyLoans(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<LoanApplication> list = loanApplicationDao.findByCustomerUserId(user.getUserId());
        return new ModelAndView("loanSummary", "userLoans", list);
    }

    // STEP 2: Show details of one specific loan
    @GetMapping("/api/loan/details")
    public String showLoanDetails(@RequestParam("loanId") Integer loanId, HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        LoanApplication loan = loanApplicationDao.findById(loanId).orElse(null);
        if (loan == null) return "redirect:/myLoans";

        model.addAttribute("loan", loan);
        return "loanDetails";
    }
}