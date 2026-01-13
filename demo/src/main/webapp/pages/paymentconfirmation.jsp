<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Payment Successful | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        .success-icon { font-size: 5rem; color: #198754; }
        .receipt-box { border: 2px dashed #dee2e6; background-color: #f8f9fa; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 text-center">
            <div class="mb-4">
                <i class="bi bi-check-circle-fill success-icon"></i>
            </div>

            <h2 class="fw-bold mb-2">Payment Successful!</h2>
            <p class="text-muted mb-4">Your repayment has been processed and updated in our records.</p>

            <c:if test="${isLoanClosed}">
                <div class="alert alert-success border-0 shadow-sm mb-4 text-start" style="border-left: 5px solid #198754;">
                    <i class="bi bi-trophy-fill me-2 text-success"></i>
                    <strong>Loan Fully Repaid!</strong> This was your final installment. Your loan account has been marked as <strong>CLOSED</strong>.
                </div>
            </c:if>

            <div class="card shadow-sm border-0 mb-4" style="border-radius: 15px;">
                <div class="card-body p-4 text-start">
                    <h5 class="fw-bold mb-3 border-bottom pb-2">Transaction Details</h5>

                    <div class="receipt-box p-3 rounded">
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Transaction ID:</span>
                            <span class="fw-bold text-primary">#${transactionId}</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Loan Account:</span>
                            <span class="fw-bold">Loan ID #${loanId}</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Amount Paid:</span>
                            <span class="fw-bold text-success">Rs. <fmt:formatNumber value="${amountPaid}" minFractionDigits="2" /></span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted">Status:</span>
                            <c:choose>
                                <c:when test="${isLoanClosed}">
                                    <span class="badge bg-dark">LOAN CLOSED</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-success">COMPLETED</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>

            <div class="d-grid gap-2 d-sm-flex justify-content-sm-center">
                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
                    <i class="bi bi-arrow-left"></i> Back to Dashboard
                </a>
                <button onclick="window.print()" class="btn btn-outline-secondary px-4">
                    <i class="bi bi-printer me-2"></i>Print Receipt
                </button>
            </div>

            <p class="mt-4 small text-muted">
                A confirmation email has been sent to your registered email address.
            </p>
        </div>
    </div>
</div>

</body>
</html>