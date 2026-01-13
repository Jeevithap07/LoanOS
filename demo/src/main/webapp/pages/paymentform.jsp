<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Make Payment | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        .payment-card { border-radius: 15px; overflow: hidden; border: none; }
        .bg-gradient-primary { background: linear-gradient(45deg, #0d6efd, #0043a8); }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <div class="card shadow-lg payment-card">
                <div class="card-header bg-gradient-primary text-white text-center py-4">
                    <i class="bi bi-shield-lock-fill fs-1 mb-2"></i>
                    <h4 class="mb-0 fw-bold">Secure EMI Payment</h4>
                    <p class="small opacity-75 mb-0">Loan Account: #${loanId}</p>
                </div>

                <div class="card-body p-4">
                    <form id="paymentForm" action="${pageContext.request.contextPath}/api/loan/processPayment" method="POST">
                        <input type="hidden" name="loanId" value="${loanId}">
                        <input type="hidden" name="repaymentId" value="${repaymentId}">

                        <div class="mb-4">
                            <label class="form-label fw-bold text-uppercase small">Payment Details</label>
                            <div class="card bg-light border-0 p-3">
                                <p class="mb-1">Installment for Loan ID: <strong>${loanId}</strong></p>
                                <p class="mb-0">EMI Amount: <strong>₹<fmt:formatNumber value="${emiAmount}" minFractionDigits="2"/></strong></p>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="displayAmount" class="form-label fw-bold text-uppercase small">Amount to Pay (INR)</label>
                            <div class="input-group input-group-lg">
                                <span class="input-group-text bg-white border-end-0 text-muted">₹</span>
                                <input type="number" step="0.01" name="paidAmount" id="displayAmount"
                                       class="form-control border-start-0 fw-bold text-primary"
                                       value="${emiAmount}" readonly required>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label fw-bold text-uppercase small">Choose Payment Method</label>
                            <select name="paymentMode" class="form-select form-select-lg" required>
                                <option value="UPI" selected>UPI (GPay, PhonePe, Paytm)</option>
                                <option value="NET_BANKING">Net Banking</option>
                                <option value="DEBIT_CARD">Debit / Credit Card</option>
                            </select>
                        </div>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-primary btn-lg shadow-sm py-3 fw-bold">
                                Confirm & Pay Now
                            </button>
                            <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${loanId}"
                               class="btn btn-link text-decoration-none text-muted small mt-2">
                                <i class="bi bi-arrow-left me-1"></i> Back to Schedule
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

<script>
    document.getElementById("paymentForm").addEventListener("submit", function(event) {
        event.preventDefault(); // Stop standard form redirect

        const form = event.target;
        const formData = new FormData(form);
        const submitBtn = form.querySelector('button[type="submit"]');

        // Visual feedback
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm"></span> Processing...';

        fetch(form.action, {
            method: 'POST',
            body: new URLSearchParams(formData),
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        })
        .then(async response => {
            if (response.ok) {
                // Success: Manually redirect to confirmation page
                // We simulate the success flow since the controller returns a JSP string
                window.location.href = "${pageContext.request.contextPath}/api/loan/myLoans?view=history";
            } else {
                // Error: Parse the JSON from GlobalExceptionHandler
                const errorData = await response.json();

                // Show CUSTOMER FRIENDLY POPUP
                alert("⚠️ " + (errorData.title || "Payment Issue") + "\n\n" + errorData.message);

                // Reset button
                submitBtn.disabled = false;
                submitBtn.innerHTML = 'Confirm & Pay Now';
            }
        })
        .catch(error => {
            alert("⚠️ Connection Error\n\nWe couldn't reach our payment servers. Please check your internet connection and try again.");
            submitBtn.disabled = false;
            submitBtn.innerHTML = 'Confirm & Pay Now';
        });
    });
</script>

</body>
</html>