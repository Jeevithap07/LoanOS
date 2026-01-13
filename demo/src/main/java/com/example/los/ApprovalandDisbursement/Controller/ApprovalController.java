package com.example.los.ApprovalandDisbursement.Controller;

import com.example.los.ApprovalandDisbursement.Dao.ApprovalDao;
import com.example.los.ApprovalandDisbursement.Service.ApprovalService;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/officer")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final SubmitApplicationService submitApplicationService;
    private final ApprovalDao approvalDao;

    // Constructor Injection

    public ApprovalController(ApprovalService approvalService,
                              SubmitApplicationService submitApplicationService,
                              ApprovalDao approvalDao) {
        this.approvalService = approvalService;
        this.submitApplicationService = submitApplicationService;
        this.approvalDao = approvalDao;
    }

    // 1. ACTIVE LOANS QUEUE
    @GetMapping("/approveApplication")
    public String showApproveQueue(Model model) {
        List<LoanApplication> pendingApps = approvalService.getLoansByStatus("PENDING");
        model.addAttribute("loanList", pendingApps);
        model.addAttribute("title", "Pending Application Queue");
        return "applicationActionCenter";
    }

    // 2. CLOSED LOANS
    @GetMapping("/rejections")
    public String showRejections(Model model) {
        List<LoanApplication> rejectedApps = approvalService.getLoansByStatus("REJECTED");
        model.addAttribute("loanList", rejectedApps);
        model.addAttribute("title", "Rejected Applications History");
        return "rejectionsLayout";
    }

    // 3. DISBURSEMENTS VIEW
    @GetMapping("/disburseFunds")
    public String showDisbursementQueue(Model model) {
        List<Loan> allActiveLoans = approvalService.getAllActiveLoans();

        List<Loan> pending = allActiveLoans.stream()
                .filter(l -> l.getDisbursementDate() == null)
                .collect(Collectors.toList());

        List<Loan> history = allActiveLoans.stream()
                .filter(l -> l.getDisbursementDate() != null)
                .collect(Collectors.toList());

        model.addAttribute("loanList", pending);
        model.addAttribute("historyList", history);
        model.addAttribute("title", "Fund Disbursement Desk");
        return "disbursementsLayout";
    }

    // 4. SEARCH LOGIC
    @GetMapping("/search")
    public String searchApplications(
            @RequestParam(value = "searchTerm", required = false) String searchTerm,
            @RequestParam(value = "status", required = false, defaultValue = "ACTIVE") String status,
            Model model) {

        List<Loan> results = approvalService.searchLoans(searchTerm, status);
        model.addAttribute("loanList", results);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("title", "Global Loan Registry");

        return "searchLayout";
    }

    // 5. REVIEW FORM
    @GetMapping("/reviewLoan/{id}")
    public String reviewLoan(@PathVariable("id") Integer id, Model model) {
        Loan loan = approvalService.getLoanById(id);
        if (loan == null) return "redirect:/officer/disburseFunds";

        model.addAttribute("loan", loan);
        return "loanReviewForm";
    }

    // 6. PROCESS STATUS UPDATE
    @PostMapping("/updateStatus")
    @ResponseBody
    public ResponseEntity<String> updateStatus(@RequestParam("id") Integer id,
                                               @RequestParam("action") String action) {
        try {
            if ("APPROVE".equalsIgnoreCase(action)) {
                approvalService.approveApplication(id);
                return ResponseEntity.ok("APPROVED_SUCCESS");
            } else {
                approvalService.rejectApplication(id);
                return ResponseEntity.ok("REJECTED_SUCCESS");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    // 7. EXECUTE DISBURSEMENT
    @PostMapping("/executeDisbursement")
    @ResponseBody
    public String executeDisbursement(@RequestParam("id") Integer id) {
        approvalService.executeDisbursement(id);
        return "SUCCESS";
    }
}