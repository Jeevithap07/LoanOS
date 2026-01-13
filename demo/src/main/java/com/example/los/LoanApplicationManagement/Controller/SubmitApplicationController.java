package com.example.los.LoanApplicationManagement.Controller;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.RepaymentManagement.Dao.RepaymentDao;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.CreditEvaluation.Service.CreditService;
import com.example.los.LoanApplicationManagement.Service.SubmitApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/api")
public class SubmitApplicationController {

    private final SubmitApplicationService submitApplication;

    private final RepaymentDao repaymentDao;

    private final CreditService creditService;

    public SubmitApplicationController(SubmitApplicationService submitApplication, RepaymentDao repaymentDao, CreditService creditService) {
        this.submitApplication = submitApplication;
        this.repaymentDao = repaymentDao;
        this.creditService = creditService;
    }

    @GetMapping("/loan_application")
    public ModelAndView showApplication() {
        ModelAndView mv = new ModelAndView("LoanApplication");
        // Add an empty object so the form has a backing bean
        mv.addObject("loanapplication", new LoanApplication());
        return mv;
    }
    @GetMapping("/customer/status")
    public String showManagePage() {
        return "ManageApplications";
    }
    @GetMapping("/applications/list")
    public ModelAndView getAllApplications(HttpSession session) {
        ModelAndView mv = new ModelAndView("AllApplications");

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return new ModelAndView("redirect:/login");
        }

        Integer userId = loggedInUser.getUserId();
        List<LoanApplication> userApps = submitApplication.getApplicationsByUserId(userId.intValue());

        for (LoanApplication app : userApps) {
            // Use enum comparison instead of String comparison for better performance
            if (app.getStatus() == LoanApplication.Status.APPROVED) {

                // Check for pending EMIs using the corrected DAO method name
                List<Repayment> pendingEmis = repaymentDao.findByLoanIdAndPaymentStatus(app.getApplicationId(), "PENDING");

                if (pendingEmis == null || pendingEmis.isEmpty()) {
                    List<Repayment> allEmis = repaymentDao.findByLoanId(app.getApplicationId());
                    if (allEmis != null && !allEmis.isEmpty()) {
                        // Directly set the enum value
                        app.setStatus(LoanApplication.Status.CLOSED);
                    }
                }
            }
        }

        mv.addObject("applications", userApps);
        return mv;
    }
    @GetMapping("/application/details")
    public ModelAndView getApplicationById(@RequestParam("id") Integer ApplicationId) {
        ModelAndView mv = new ModelAndView();

        Optional<LoanApplication> appOpt = submitApplication.getApplicationById(ApplicationId);

        if (appOpt.isPresent()) {
            LoanApplication app = appOpt.get();

            // --- DYNAMIC STATUS CHECK FOR SINGLE VIEW ---
            if (app.getStatus() == LoanApplication.Status.APPROVED) {
                // Check if there are any PENDING repayments left
                List<Repayment> pendingEmis = repaymentDao.findByLoanIdAndPaymentStatus(app.getApplicationId(), "PENDING");

                // If approved but 0 pending EMIs, and at least one EMI exists, mark as CLOSED
                if (pendingEmis == null || pendingEmis.isEmpty()) {
                    List<Repayment> allEmis = repaymentDao.findByLoanId(app.getApplicationId());
                    if (allEmis != null && !allEmis.isEmpty()) {
                        app.setStatus(LoanApplication.Status.CLOSED);
                    }
                }
            }

            mv.setViewName("ApplicationDetails");
            mv.addObject("app", app);
        } else {
            mv.setViewName("ManageApplications"); // Redirect back to manage page
            mv.addObject("serverError", "Application ID " + ApplicationId + " not found.");
        }
        return mv;
    }

    @PostMapping("/loan/apply")
    public ModelAndView submitApplication(@Valid @ModelAttribute("loanapplication") LoanApplication loanApplication,
                                          BindingResult result,
                                          HttpSession session) {
        ModelAndView mv = new ModelAndView();
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return new ModelAndView("redirect:/login");
        }

        loanApplication.setCustomer(loggedInUser);
        if (loanApplication.getStatus() == null) {
            loanApplication.setStatus(LoanApplication.Status.PENDING);
        }

        if (result.hasErrors()) {
            mv.setViewName("LoanApplication");
            mv.addObject("serverError", "Invalid details.");
            return mv;
        }

        boolean isSaved = submitApplication.submitApplication(loanApplication);

        if (isSaved) {
            try {
                creditService.evaluateCreditScore(loggedInUser.getUserId().intValue());
            } catch (Exception e) {
                System.err.println("Note: Credit scoring failed, but application was saved.");
            }

            // --- FIX IS HERE ---
            // 1. Store in session (as you were doing)
            session.setAttribute("applicationId", loanApplication.getApplicationId());

            // 2. Add to ModelAndView so the JSP can access it using ${loanId}
            mv.addObject("loanId", loanApplication.getApplicationId());
            // --------------------

            mv.setViewName("LoanApplicationSubmitted");
        } else {
            mv.setViewName("SubmissionFailed");
        }
        return mv;
    }

}
