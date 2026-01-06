<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quick Pay | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">
<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-lg border-0">
                <div class="card-body p-4">
                    <div class="text-center mb-4">
                        <div class="display-6 text-primary"><i class="bi bi-lightning-charge-fill"></i></div>
                        <h3 class="fw-bold">Quick Pay</h3>
                        <p class="text-muted">Enter the amount you wish to pay for Loan ID: #${loanId}</p>
                    </div>

                    <form action="${pageContext.request.contextPath}/api/loan/processPayment" method="POST">
                        <input type="hidden" name="loanId" value="${loanId}">

                        <div class="mb-4">
                            <label class="form-label fw-bold">Amount to Pay (Rs.)</label>
                            <input type="number" step="0.01" name="paidAmount"
                                   class="form-control form-control-lg border-primary"
                                   placeholder="e.g. 5000.00" required autofocus>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small fw-bold">Payment Method</label>
                            <select class="form-select" name="paymentMode" required>
                                <option value="UPI">UPI (Google Pay/PhonePe)</option>
                                <option value="NET_BANKING">Net Banking</option>
                                <option value="DEBIT_CARD">Debit Card</option>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary btn-lg w-100 shadow-sm">
                            Proceed to Payment
                        </button>
                    </form>

                    <div class="mt-3 text-center">
                        <a href="${pageContext.request.contextPath}/api/dashboard" class="text-decoration-none text-muted small">
                            <i class="bi bi-arrow-left"></i> Cancel and return to Dashboard
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>