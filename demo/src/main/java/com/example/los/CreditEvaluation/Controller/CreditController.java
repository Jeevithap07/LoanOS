package com.example.los.CreditEvaluation.Controller;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.CreditEvaluation.Entity.CreditReport;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.ApprovalandDisbursement.Service.ApprovalService;
import com.example.los.CreditEvaluation.Service.CreditService;
import com.example.los.RepaymentManagement.Service.RepaymentService;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

@Controller
@RequestMapping("/officer/credit") // FIX: Added /officer prefix to resolve 404
public class CreditController {

    private final SubmitApplicationService submitApplicationService;

    private final ApprovalService approvalService;

    private final CreditService creditService;

    private final RepaymentService repaymentService;

    private final ApprovalDao approvalDao;

    public CreditController(SubmitApplicationService submitApplicationService, ApprovalService approvalService, CreditService creditService, RepaymentService repaymentService, ApprovalDao approvalDao) {
        this.submitApplicationService = submitApplicationService;
        this.approvalService = approvalService;
        this.creditService = creditService;
        this.repaymentService = repaymentService;
        this.approvalDao = approvalDao;
    }
    /**
     * SHOW ALL EVALUATIONS
     * Opens a page that lists every customer's credit risk report
     * so the officer can see who is safe to lend to.
     */
    @GetMapping("/evaluations")
    public String showEvaluations(Model model) {
        List<CreditReport> allReports = creditService.getAllReports();
        model.addAttribute("reports", allReports);
        model.addAttribute("title", "Risk Assessment Queue");
        return "credit-evaluations";
    }

    /**
     * RE-CALCULATE CREDIT SCORE
     * When an officer clicks a button, this tells the system to look at a
     * specific customer's data and update their credit score/risk level.
     */
    @PostMapping("/reevaluate/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> evaluateCreditScore(@PathVariable("id") Integer customerId) {
        Map<String, Object> response = new HashMap<>();

        // 1. Validation check
        if (customerId == null || customerId <= 0) {
            response.put("success", false);
            response.put("message", "Validation Error: Customer ID must be a positive integer.");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            // 2. Business Logic Execution
            CreditReport report = creditService.evaluateCreditScore(customerId);

            // 3. Structured Success Output
            response.put("success", true);
            response.put("message", "Credit score updated successfully for Customer ID: " + customerId);
            response.put("data", Map.of(
                    "score", report.getCreditScore(),
                    "riskLevel", report.getRiskLevel()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // 4. Clean Exception Output
            response.put("success", false);
            response.put("title", "Processing Error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * VIEW CUSTOMER'S LOAN HISTORY
     * Takes a customer ID and finds all their loan applications.
     * It also checks which loans are fully paid off and which ones
     * are still waiting for money to be sent.
     */
    @GetMapping("/applications/{customerId}")
    public String viewApplications(@PathVariable Integer customerId, Model model) {
        List<LoanApplication> apps = submitApplicationService.getApplicationsByUserId(customerId);

        // Logic to find loans that are finished (Paid off)
        List<Integer> closedLoanIds = apps.stream()
                .filter(app -> "APPROVED".equalsIgnoreCase(app.getStatus().toString()))
                .filter(app -> {
                    Loan loan = approvalService.getLoanByAppId(app.getApplicationId());
                    return loan != null &&
                            loan.getDisbursementDate() != null &&
                            repaymentService.isLoanFullyPaid(app.getApplicationId());
                })
                .map(LoanApplication::getApplicationId)
                .toList();

        // Logic to find loans that are approved but the customer hasn't received the cash yet
        List<Integer> undisbursedLoanIds = apps.stream()
                .filter(app -> "APPROVED".equalsIgnoreCase(app.getStatus().toString()))
                .filter(app -> {
                    Loan loan = approvalService.getLoanByAppId(app.getApplicationId());
                    return loan == null || loan.getDisbursementDate() == null;
                })
                .map(LoanApplication::getApplicationId)
                .toList();

        model.addAttribute("applications", apps);
        model.addAttribute("closedLoanIds", closedLoanIds);
        model.addAttribute("undisbursedLoanIds", undisbursedLoanIds);
        model.addAttribute("customerId", customerId);

        return "view-applications-list";
    }

    /**
     * VIEW FULL SCORE DETAILS (Officer View)
     * Shows the officer a detailed breakdown of a customer's credit report.
     */
    /**
     * VIEW FULL SCORE DETAILS (JSON View)
     * Returns a specific message/data for a customer's credit report.
     */
    @GetMapping("/report/{id}")
    @ResponseBody // This ensures you get a "particular message" (JSON)
    public ResponseEntity<Map<String, Object>> viewDetailedReport(@PathVariable("id") Integer customerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            CreditReport report = creditService.getReportByUserId(customerId);
            if (report == null) {
                response.put("success", false);
                response.put("message", "Credit report not found for Customer ID: " + customerId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            // The Particular Message Structure
            response.put("success", true);
            response.put("data", Map.of(
                    "score", report.getCreditScore(),
                    "riskLevel", report.getRiskLevel(),
                    "status", "Assessment retrieved successfully"
            ));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * VIEW MY OWN SCORE (Customer View)
     * Allows a logged-in customer to see their own credit report and risk level.
     */
    @GetMapping("/my-score")
    public String showCustomerScore(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) return "redirect:/login";

        // FIX: user.getUserId() now returns Integer directly
        CreditReport report = creditService.getReportByUserId(loggedInUser.getUserId());
        model.addAttribute("report", report);
        return "customer-score-view";
    }

    /**
     * DOWNLOAD PDF REPORT
     * Creates a PDF document on the fly containing the customer's risk info
     * and downloads it to the officer's computer.
     */
    @GetMapping("/download-report/{id}")
    public void downloadReport(@PathVariable("id") Integer customerId, HttpServletResponse response) throws IOException {

        // FIX: Removed customerId.longValue()
        CreditReport report = creditService.getReportByUserId(customerId);

        if (report == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Credit Report not found");
            return;
        }

        // Tell the browser we are sending a PDF file
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Credit_Report_CU" + customerId + ".pdf");

        // Write the data into the PDF using the iText library
        try (PdfWriter writer = new PdfWriter(response.getOutputStream());
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            document.add(new Paragraph("LOANOS - OFFICIAL RISK ASSESSMENT").setBold().setFontSize(18));
            document.add(new Paragraph("Generated by: Loan Officer System"));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Customer ID   : CU-" + customerId));
            document.add(new Paragraph("Report Ref    : #RE-" + report.getReportId()));
            document.add(new Paragraph("Credit Score  : " + report.getCreditScore()));
            document.add(new Paragraph("Risk Category : " + report.getRiskLevel()));
            document.add(new Paragraph("Generated Date: " + java.time.LocalDate.now()));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("\nDisclaimer: This report is for internal banking use only."));
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error generating PDF");
        }
    }
}