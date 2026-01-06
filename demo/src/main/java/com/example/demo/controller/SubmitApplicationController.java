package com.example.demo.controller;

import com.example.demo.dao.RepaymentDao;
import com.example.demo.entity.LoanApplication;
import com.example.demo.entity.Repayment;
import com.example.demo.entity.User;
import com.example.demo.service.SubmitApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.util.Optional;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/api")
public class SubmitApplicationController {
    @Autowired
    SubmitApplicationService submitApplication;
    // Import your RepaymentDao at the top
    @Autowired
    RepaymentDao repaymentDao;

//    @GetMapping("/loan/viewSchedule")
//    public ModelAndView viewSchedule(@RequestParam("loanId") Integer loanId) {
//        ModelAndView mv = new ModelAndView("emischedule"); // matches emischedule.jsp
//
//        // Fetch the list of repayments from the database
//        List<Repayment> schedule = repaymentDao.findByLoanId(loanId);
//
//        // Add the data that your JSP expects
//        mv.addObject("scheduleList", schedule);
//        mv.addObject("currentLoanId", loanId);
//
//        return mv;
//    }

    @GetMapping("/loan_application")
    public ModelAndView showApplication() {
        ModelAndView mv = new ModelAndView("LoanApplication");
        // Add an empty object so the form has a backing bean
        mv.addObject("loanapplication", new LoanApplication());
        return mv;
    }

    @PostMapping("/loan/apply")
    public ModelAndView submitApplication(@Valid @ModelAttribute("loanapplication") LoanApplication loanApplication,
                                          BindingResult result,
                                          HttpSession session) {
        ModelAndView mv = new ModelAndView();

        // 1. Get the logged-in user object from the session
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return new ModelAndView("redirect:/login"); // Redirect if session expired
        }

        // 2. Manually attach the user to the loan application
        loanApplication.setCustomer(loggedInUser);

        // 3. Set default status if not set in entity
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
            session.setAttribute("applicationId", loanApplication.getApplicationId());
            mv.setViewName("LoanApplicationSubmitted");
        } else {
            mv.setViewName("SubmissionFailed");
        }
        return mv;
    }
    @GetMapping("/customer/status")
    public String showManagePage() {
        return "ManageApplications";
    }
    @GetMapping("/applications/list")
    public ModelAndView getAllApplications(HttpSession session) {
        ModelAndView mv = new ModelAndView("AllApplications");

        // 1. Get the User object from session
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return new ModelAndView("redirect:/login");
        }

        // 2. Extract the Long userId and fetch applications
        Long userId = loggedInUser.getUserId();
        List<LoanApplication> userApps = submitApplication.getApplicationsByUserId(userId);

        mv.addObject("applications", userApps);
        return mv;
    }
    @GetMapping("/application/details")
    public ModelAndView getApplicationById(@RequestParam("id") Integer ApplicationId) {
        ModelAndView mv = new ModelAndView();

        // Service call using Integer
        Optional<LoanApplication> app = submitApplication.getApplicationById(ApplicationId);

        if (app.isPresent()) {
            // THIS NAME MUST MATCH THE FILENAME EXACTLY (Case Sensitive)
            mv.setViewName("ApplicationDetails");
            mv.addObject("app", app.get());
        } else {
            // Fallback if ID doesn't exist in DB
            mv.setViewName("MyApplicationsGateway");
            mv.addObject("serverError", "Application ID " + ApplicationId + " not found.");
        }
        return mv;
    }

//    @GetMapping("/loan/paymentForm")
//    public String processPayment(@RequestParam("loanId") Integer loanId,
//                                 @RequestParam("amount") BigDecimal amount) {
//
//        // 1. Find the oldest 'PENDING' EMI for this loan
//        List<Repayment> schedule = repaymentDao.findByLoanId(loanId);
//        Repayment oldestEmi = schedule.stream()
//                .filter(r -> r.getPaymentStatus().equals("PENDING"))
//                .findFirst()
//                .orElse(null);
//
//        if (oldestEmi != null) {
//            // 2. Mark it as PAID
//            oldestEmi.setPaymentStatus("PAID");
//            // Update the date to when it was actually paid
//            oldestEmi.setDueDate(java.time.LocalDate.now());
//            repaymentDao.save(oldestEmi);
//        }
//
//        // 3. Redirect back to the schedule (it will now be filtered)
//        return "redirect:/api/loan/viewSchedule?loanId=" + loanId;
//    }

//    @GetMapping("/loan/history")
//    public ModelAndView viewHistory(@RequestParam("loanId") Integer loanId) {
//        ModelAndView mv = new ModelAndView("repaymentHistory"); // You'll need this JSP
//
//        // Fetch all repayments
//        List<Repayment> allRepayments = repaymentDao.findByLoanId(loanId);
//
//        // Filter only PAID ones for history
//        List<Repayment> history = allRepayments.stream()
//                .filter(r -> r.getPaymentStatus().equals("PAID"))
//                .toList();
//
//        mv.addObject("historyList", history);
//        mv.addObject("loanId", loanId);
//        return mv;
//    }
}
