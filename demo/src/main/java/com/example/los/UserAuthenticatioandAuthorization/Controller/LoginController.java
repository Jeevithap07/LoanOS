package com.example.los.UserAuthenticatioandAuthorization.Controller;

import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.UserAuthenticatioandAuthorization.Service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/api")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    /**
     * SHOW LOGIN PAGE
     * When the user visits /api/home, this prepares a blank 'User' object
     * and sends them to the LoginPage.jsp so they can type in their details.
     */
    @GetMapping("/home")
    public ModelAndView loginpageview() {
        ModelAndView mv = new ModelAndView("LoginPage");
        mv.addObject("user", new User());
        return mv;
    }

    /**
     * PROCESS LOGIN FORM
     * Takes the username/password from the user.
     * 1. Checks if the data format is valid.
     * 2. Asks the database if the user exists.
     * 3. If yes, saves the user details in a 'Session' (like a digital badge).
     */
    @PostMapping("/login")
    public ModelAndView login(@Valid @ModelAttribute("user") User user,
                              BindingResult result,
                              HttpSession session) {
        ModelAndView mv = new ModelAndView();

        // Error check: Did they leave fields empty or type the wrong format?
        if(result.hasErrors()){
            mv.setViewName("LoginPage");
            mv.addObject("message", "Invalid Details, Please check your input!");
            mv.setStatus(HttpStatus.BAD_REQUEST);
            return mv;
        }

        try {
            // Check credentials against the DB
            User authenticatedUser = loginService.authenticateUser(user);
            if (authenticatedUser != null) {
                // Store the user in the session so the website "remembers" them
                session.setAttribute("loggedInUser", authenticatedUser);

                mv.setViewName("LoginSuccess");
                mv.addObject("Name", authenticatedUser.getUserName());
                mv.addObject("Role", authenticatedUser.getRole());
                mv.setStatus(HttpStatus.OK);
            }
        } catch (RuntimeException e) {
            // If password is wrong or user not found
            mv.setViewName("LoginFailure");
            mv.addObject("message", e.getMessage());
            mv.setStatus(HttpStatus.UNAUTHORIZED);
        }
        return mv;
    }

    /**
     * LOGOUT
     * Deletes the user's session (takes away their "digital badge")
     * and sends them to a logout confirmation page.
     */
    @GetMapping("/logout")
    public ModelAndView logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // Destroys the session
        }
        ModelAndView mv = new ModelAndView("Logout");
        mv.addObject("message", "You have been logged out successfully.");
        return mv;
    }

    /**
     * VIEW DASHBOARD
     * Checks the session to see if a user is logged in.
     * If yes, shows the Dashboard. If no, sends them back to the login page.
     */
    @GetMapping("/dashboard")
    public ModelAndView showDashboard(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return new ModelAndView("redirect:/api/home");
        }
        ModelAndView mv = new ModelAndView("Dashboard");
        mv.addObject("user", user);
        return mv;
    }

    /**
     * VIEW PROFILE
     * Shows the personal details (like name, email, role) of the
     * currently logged-in user.
     */
    @GetMapping("/profile")
    public ModelAndView getUserProfile(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return new ModelAndView("redirect:/api/home");
        }
        ModelAndView mv = new ModelAndView("UserProfile");
        mv.addObject("user", user);
        mv.addObject("loggedInUser", user);
        return mv;
    }
}