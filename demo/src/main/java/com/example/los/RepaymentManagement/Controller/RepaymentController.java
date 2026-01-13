package com.example.los.RepaymentManagement.Controller;

import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.RepaymentManagement.Service.RepaymentService;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import com.example.los.RepaymentManagement.Exception.LoanException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/api/loan")
public class RepaymentController {

    private final RepaymentService repaymentService;

    private final ApprovalDao approvalDao;

    private final SubmitApplicationService submitApplicationService;

    public RepaymentController(RepaymentService repaymentService, ApprovalDao approvalDao, SubmitApplicationService submitApplicationService) {
        this.repaymentService = repaymentService;
        this.approvalDao = approvalDao;
        this.submitApplicationService = submitApplicationService;
    }

    /**
     * View the list of PENDING EMIs for a specific loan.
     */
    @GetMapping("/myLoans")
    public String showMyLoans(@RequestParam(value = "view", required = false) String view,
                              HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        List<LoanApplication> userLoans = submitApplicationService.getApplicationsByCustomerId(user.getUserId().intValue());

        List<LoanApplication> filteredLoans;

        if ("schedule".equalsIgnoreCase(view)) {
            // FOR EMI SCHEDULE:
            // 1. Status must be APPROVED
            // 2. Loan must be disbursed (has at least one pending EMI)
            filteredLoans = userLoans.stream()
                    .filter(loan -> "APPROVED".equalsIgnoreCase(loan.getStatus().name()))
                    .filter(loan -> {
                        List<Repayment> pending = repaymentService.getUpcomingScheduleByAppId(loan.getApplicationId());
                        return pending != null && !pending.isEmpty();
                    })
                    .toList();
        } else {
            // FOR HISTORY/SUMMARY:
            // Show APPROVED (only if disbursed) and CLOSED loans.
            filteredLoans = userLoans.stream().filter(loan -> {
                String status = loan.getStatus().name();
                if ("CLOSED".equalsIgnoreCase(status)){
                    return true;
                }
                if ("APPROVED".equalsIgnoreCase(status)) {
                    // Check if loan has any EMI records (indicating disbursement)
                    boolean hasHistory = !repaymentService.getRepaymentHistory(loan.getApplicationId()).isEmpty();
                    boolean hasSchedule = !repaymentService.getUpcomingScheduleByAppId(loan.getApplicationId()).isEmpty();
                    return hasHistory || hasSchedule;
                }
                return false;
            })
            .toList();
        }

        model.addAttribute("userLoans", filteredLoans);
        model.addAttribute("viewMode", view);
        return "loanSummary";
    }
    @GetMapping("/viewSchedule")
    public String viewSchedule(@RequestParam("loanId") Integer appId,
                               @RequestParam(value = "view", required = false) String view,
                               Model model) {

        // FIX: Extract the object from Optional using .orElse(null)
        LoanApplication loanApp = submitApplicationService.getApplicationById(appId).orElse(null);

        // Fetch the PENDING installments
        List<Repayment> schedule = repaymentService.getUpcomingScheduleByAppId(appId);

        // If no pending EMIs are found
        if (schedule == null || schedule.isEmpty()) {
            model.addAttribute("viewMode", view);

            // Check if loan is still in PENDING/NEW status
            if (loanApp != null && !"APPROVED".equalsIgnoreCase(loanApp.getStatus().toString())) {
                model.addAttribute("message", "Your application is currently " + loanApp.getStatus() +
                        ". Your EMI schedule will be generated automatically once the Loan Officer approves and disburses the funds.");
                model.addAttribute("loanStatus", loanApp.getStatus().toString());
                model.addAttribute("isSuccess", false); // Shows the 'Waiting' UI
            }
            // If it was APPROVED but list is empty, it means it's finished
            else {
                model.addAttribute("message", "Congratulations! You have no pending installments for this loan. All EMIs have been successfully cleared.");
                model.addAttribute("loanStatus", "FULLY PAID / COMPLETED");
                model.addAttribute("isSuccess", true); // Shows the 'Success' UI
            }

            return "noPendingEmis";
        }

        model.addAttribute("scheduleList", schedule);
        model.addAttribute("currentLoanId", appId);
        model.addAttribute("viewMode", view);

        return "emischedule";
    }
    /**
     * Show the secure payment form for a specific EMI installment.
     */
    @GetMapping("/paymentForm")
    public String showPaymentForm(@RequestParam("loanId") Integer loanId,
                                  @RequestParam("amount") Double amount,
                                  @RequestParam("repaymentId") Integer repaymentId,
                                  HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        model.addAttribute("loanId", loanId);
        model.addAttribute("emiAmount", amount);
        model.addAttribute("repaymentId", repaymentId);
        return "paymentform";
    }

    /**
     * Finalize the payment processing and update the database.
     */
    @PostMapping("/processPayment")
    public String processPayment(@RequestParam("repaymentId") Integer repaymentId,
                                 @RequestParam("loanId") Integer loanId, // This is coming from the UI as Application ID
                                 @RequestParam("paidAmount") Double paidAmount,
                                 @RequestParam("paymentMode") String paymentMode,
                                 HttpSession session, Model model) {
        if (paidAmount == null || paidAmount <= 0) {
            throw new LoanException("Invalid payment amount. Please try again.");
        }

        // FIX: Change .findById(loanId) to .findByApplicationId(loanId)
        // This ensures we find the loan linked to the Application ID 34
        Loan loanRecord = approvalDao.findByApplicationId(loanId);

        if (loanRecord == null) {
            throw new LoanException("Loan record not found for Application ID: " + loanId);
        }

        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        try {
            repaymentService.makeRepayment(repaymentId, paymentMode);
        } catch (Exception e) {
            throw new LoanException("Failed to process payment database update.");
        }

        List<Repayment> remainingSchedule = repaymentService.getUpcomingScheduleByAppId(loanId);

        if (remainingSchedule == null || remainingSchedule.isEmpty()) {
            loanRecord.setLoanStatus(Loan.LoanStatus.CLOSED);
            approvalDao.save(loanRecord);
            model.addAttribute("isLoanClosed", true);
        }

        model.addAttribute("loanId", loanId);
        model.addAttribute("amountPaid", paidAmount);
        model.addAttribute("transactionId", "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return "paymentconfirmation";
    }

    /**
     * View the list of all successfully PAID EMIs (History).
     */
    @GetMapping("/history")
    public String viewHistory(@RequestParam("loanId") Integer loanId,
                              @RequestParam(value = "view", required = false) String view,
                              HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        List<Repayment> history = repaymentService.getRepaymentHistory(loanId);
        model.addAttribute("historyList", history);
        model.addAttribute("currentLoanId", loanId);
        model.addAttribute("viewMode", view);
        return "repaymenthistory"; // Matches your JSP name
    }
    @PostMapping("/downloadSummary")
    public void downloadSummary(@RequestParam("loanId") Integer loanId,
                                @RequestParam(value = "selectedIds", required = false) List<Integer> selectedIds,
                                HttpServletResponse response) throws IOException {

        if (selectedIds == null || selectedIds.isEmpty()) {
            response.sendRedirect("/api/loan/downloadPage?loanId=" + loanId);
            return;
        }

        // Set Response Headers for PDF
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Loan_Statement_" + loanId + ".pdf");

        // 1. Fetch the records
        List<Repayment> allHistory = repaymentService.getRepaymentHistory(loanId);

        // 2. Filter to only include items checked by the user
        List<Repayment> selectedHistory = allHistory.stream()
                .filter(r -> selectedIds.contains(r.getRepaymentId()))
                .toList();

        // 3. Call the PDF generator (Assuming it's in your service)
        repaymentService.generatePdfSummary(selectedHistory, response);
    }
    @GetMapping("/dashboard")
    public String goToDashboard(HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        return "dashboard"; // Accessible at /api/loan/dashboard
    }
    @GetMapping("/details")
    public String showLoanDetails(@RequestParam("loanId") Integer loanId,
                                  @RequestParam(value = "view", required = false) String view,
                                  Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        // FIX: Replaced loanApplicationDao with submitApplicationService
        // We get the LoanApplication details for the view
        LoanApplication loan = submitApplicationService.getApplicationById(loanId).orElse(null);

        if (loan == null) {
            return "redirect:/api/loan/myLoans?view=" + (view != null ? view : "");
        }

        model.addAttribute("loan", loan);
        model.addAttribute("viewMode", view);

        return "loanDetails";
    }
    @GetMapping("/downloadPage")
    public String showDownloadPage(@RequestParam("loanId") Integer loanId,
                                   @RequestParam(value = "view", required = false) String view,
                                   HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) return "redirect:/login";

        // Fetch history specifically for the download table
        List<Repayment> history = repaymentService.getRepaymentHistory(loanId);

        model.addAttribute("historyList", history);
        model.addAttribute("loanId", loanId);
        model.addAttribute("viewMode", view);
        return "downloadsummary";
    }
    // Add this method to your RepaymentController.java

    @GetMapping("/support/help") // This maps to /api/loan/support/help
    public String showHelpDesk(HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        return "helpdesk";
    }
}