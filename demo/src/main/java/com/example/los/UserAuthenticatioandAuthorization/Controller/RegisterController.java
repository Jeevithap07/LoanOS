package com.example.los.UserAuthenticatioandAuthorization.Controller;

import com.example.los.UserAuthenticatioandAuthorization.Entity.User;
import com.example.los.UserAuthenticatioandAuthorization.Service.RegisterService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Validated
@RequestMapping("/api")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {

        this.registerService = registerService;
    }

    /**
     * LANDING PAGE
     * Simply opens the main index page of the application.
     */
    @GetMapping("/")
    public String index(HttpSession session) {
        return "index";
    }

    /**
     * SHOW REGISTRATION FORM
     * Opens the blank form where a new user can type their details.
     */
    @GetMapping("/User_register_form")
    public ModelAndView showUserRegisterForm() {
        return new ModelAndView("RegistrationForm");
    }

    /**
     * USERNAME AVAILABILITY CHECK
     * Used by the frontend (AJAX) to check if a username is already
     * in use while the user is still typing.
     */
    @GetMapping("/check-username")
    @ResponseBody
    public boolean checkUsername(@RequestParam String username) {
        // Returns true if taken, false if available
        return registerService.isUsernameTaken(username);
    }

    /**
     * PROCESS REGISTRATION
     * This handles the actual 'Submit' button click.
     * 1. Validates input format (e.g., valid email).
     * 2. Checks if the username is already taken.
     * 3. Checks if a user with that email already exists.
     * 4. Saves the user if everything is okay.
     */
    @PostMapping("/register_user")
    public ModelAndView registerUser(@Valid @ModelAttribute("user") User user,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes) {
        ModelAndView mv = new ModelAndView();

        // 1. Check for Validation Errors (e.g., empty fields, short passwords)
        if (result.hasErrors()) {
            mv.setViewName("RegistrationForm");
            mv.addObject("serverError", "Invalid details. Please check requirements.");
            return mv;
        }

        // 2. Double-check username specifically
        if (registerService.isUsernameTaken(user.getUserName())) {
            mv.setViewName("RegistrationForm");
            mv.addObject("serverError", "Username already taken! Please choose another.");
            return mv;
        }

        // 3. Check if user already exists based on name AND email
        if (registerService.validateUserUniqueness(user.getUserName(), user.getEmail())) {
            // If they exist, tell them to login instead
            redirectAttributes.addFlashAttribute("errorMessage", "User already exists! Please Login.");
            mv.setViewName("redirect:/api/home");
            return mv;
        }

        // 4. Try to save the user to the Database
        boolean isSaved = registerService.insertDB(user);

        if (isSaved) {
            // If saved successfully, show the success screen
            mv.setViewName("RegisterSuccess");
            mv.addObject("name", user.getUserName());
        } else {
            // If something went wrong in the DB, show the failure screen
            mv.setViewName("RegisterFailure");
        }

        return mv;
    }
}