package com.example.los.LoanApplicationManagement.Controller;

import com.example.los.LoanApplicationManagement.Entity.LoanApplication;
import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.LoanApplicationManagement.Service.UpdateApplicationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // CORRECTED IMPORT: Standard Spring UI Model
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/api")
public class UpdateApplicationController {

    @Autowired
    private UpdateApplicationService updateService;

    /**
     * Shows the UpdateApplication.jsp form
     * Automatically fetches rejected applications for the logged-in user
     */
    @GetMapping("/application/edit")
    public String showUpdatePage(@RequestParam(value = "selectedId", required = false) Integer selectedId,
                                 HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        // 1. Always fetch the list of rejected applications
        List<LoanApplication> rejectedApps = updateService.getRejectedApplicationsByUserId(user.getUserId());
        model.addAttribute("rejectedApps", rejectedApps);

        // 2. If the user clicked "Update" from the table, this ID triggers Step 2 in the JSP
        if (selectedId != null) {
            model.addAttribute("selectedAppId", selectedId);
        }

        return "UpdateApplication";
    }

    /**
     * Handles the POST request from the update form
     * Updates the loan amount and type, and resets status to PENDING
     */
    @PostMapping("/application/update")
    public ModelAndView updateApplication(@RequestParam("applicationId") Integer id,
                                          @RequestParam("loanAmount") BigDecimal amount,
                                          @RequestParam("loanType") LoanApplication.LoanType type) {

        ModelAndView mv = new ModelAndView();

        // Service logic to update the DB and change status REJECTED -> PENDING
        boolean success = updateService.updateRejectedApplication(id, amount, type);

        if (success) {
            // Redirect to the applications list upon successful update
            mv.setViewName("redirect:/api/applications/list");
        } else {
            // Stay on the update page and show an error message
            mv.setViewName("UpdateApplication");
            mv.addObject("error", "Could not update. Please verify the Application selection and try again.");
        }

        return mv;
    }
}