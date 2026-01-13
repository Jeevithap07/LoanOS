package com.example.los.RepaymentManagement.Exception;

// Spring Framework Imports
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

// Java Utility Imports
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * The Universal Customer-Friendly Handler
     * Catches EVERYTHING (LoanException, NullPointerException, SQL Errors, etc.)
     * and returns a "System Glitch" popup response.
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleAllErrors(Exception ex) {
        Map<String, Object> response = new HashMap<>();

        // 1. Log the real error in the IDE console for the developer to fix
        System.err.println("CUSTOMER-FACING ERROR TRIGGERED:");
        ex.printStackTrace();

        // 2. Prepare the friendly response for the Customer Popup
        response.put("success", false);
        response.put("title", "System Glitch");
        response.put("message", "We're experiencing a technical delay. No money has been deducted. Please try again shortly.");

        // Return 500 Internal Server Error to trigger the 'catch' block in JavaScript
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}