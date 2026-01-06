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
        .payment-card {
            border-radius: 15px;
            overflow: hidden;
            border: none;
        }
        .form-label {
            font-size: 0.9rem;
            color: #555;
            margin-bottom: 0.5rem;
        }
        .bg-gradient-primary {
            background: linear-gradient(45deg, #0d6efd, #0043a8);
        }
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
                    <form action="${pageContext.request.contextPath}/api/loan/processPayment" method="POST">
                        <input type="hidden" name="loanId" value="${loanId}">

                        <div class="mb-4">
                            <label class="form-label fw-bold text-uppercase small">Payment Type</label>
                            <div class="card bg-light border-0">
                                <div class="card-body py-2">
                                    <div class="form-check mb-2">
                                        <input class="form-check-input" type="radio" name="payType" id="fullPay" value="FULL" checked onclick="toggleAmount(false)">
                                        <label class="form-check-label fw-semibold" for="fullPay">
                                            Full EMI Amount (Rs. <fmt:formatNumber value="${emiAmount}" minFractionDigits="2"/>)
                                        </label>
                                    </div>
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="payType" id="partialPay" value="PARTIAL" onclick="toggleAmount(true)">
                                        <label class="form-check-label fw-semibold" for="partialPay">
                                            Partial Repayment
                                        </label>
                                    </div>
                                </div>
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
                            <div id="amountHelp" class="form-text text-info" style="display: none;">
                                <i class="bi bi-info-circle me-1"></i> You can now edit the amount above.
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label fw-bold text-uppercase small">Choose Payment Method</label>
                            <select name="paymentMode" class="form-select form-select-lg" required>
                                <option value="UPI" selected>UPI (GPay, PhonePe, Paytm)</option>
                                <option value="NET_BANKING">Net Banking</option>
                                <option value="DEBIT_CARD">Debit / Credit Card</option>
                                <option value="WALLET">Digital Wallet</option>
                            </select>
                        </div>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-primary btn-lg shadow-sm py-3 fw-bold">
                                Confirm & Pay Now
                            </button>
                            <a href="${pageContext.request.contextPath}/api/loan/schedule?loanId=${loanId}"
                               class="btn btn-link text-decoration-none text-muted small mt-2">
                                <i class="bi bi-arrow-left me-1"></i> Back to Schedule
                            </a>
                        </div>
                    </form>
                </div>

                <div class="card-footer bg-white border-0 text-center pb-4">
                    <div class="d-flex justify-content-center align-items-center gap-3 opacity-50">
                        <i class="bi bi-pci-card fs-4"></i>
                        <i class="bi bi-shield-check fs-4"></i>
                        <i class="bi bi-lock-fill fs-4"></i>
                    </div>
                    <p class="text-muted extra-small mt-2 mb-0" style="font-size: 0.75rem;">
                        Your transaction is secured with 256-bit SSL encryption.
                    </p>
                </div>
            </div>

        </div>
    </div>
</div>

<script>
    /**
     * Logic to handle the toggle between Full and Partial payments
     */
    function toggleAmount(isPartial) {
        const amountField = document.getElementById('displayAmount');
        const helpText = document.getElementById('amountHelp');
        const originalEmi = "${emiAmount}";

        if (isPartial) {
            // Enable editing for partial payments
            amountField.readOnly = false;
            amountField.classList.remove('text-primary');
            amountField.classList.add('border-primary');
            amountField.value = ""; // Clear for user input
            amountField.placeholder = "Enter custom amount";
            amountField.focus();
            helpText.style.display = "block";
        } else {
            // Revert to fixed EMI amount
            amountField.readOnly = true;
            amountField.classList.add('text-primary');
            amountField.classList.remove('border-primary');
            amountField.value = originalEmi;
            helpText.style.display = "none";
        }
    }
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>