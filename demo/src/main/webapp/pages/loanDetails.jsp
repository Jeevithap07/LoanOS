<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Loan Overview | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        .details-card { border-radius: 15px; border: none; overflow: hidden; }
        .info-label { color: #6c757d; font-size: 0.85rem; text-transform: uppercase; letter-spacing: 1px; }
        .info-value { font-weight: 600; color: #212529; font-size: 1.1rem; }
        .status-banner { padding: 1rem; font-weight: bold; text-align: center; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="mb-4">
        <a href="${pageContext.request.contextPath}/myLoans" class="text-decoration-none text-secondary">
            <i class="bi bi-arrow-left"></i> Back to Loan List
        </a>
    </div>

    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card details-card shadow">
                <div class="status-banner ${loan.status == 'APPROVED' ? 'bg-success-subtle text-success' : (loan.status == 'REJECTED' ? 'bg-danger-subtle text-danger' : 'bg-warning-subtle text-warning')}">
                    <i class="bi bi-info-circle-fill me-2"></i>
                    This Loan Application is currently ${loan.status}
                </div>

                <div class="card-body p-5">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 class="fw-bold mb-0">Loan Details</h2>
                            <p class="text-muted">Application ID: #${loan.applicationId}</p>
                        </div>
                        <div class="text-end">
                            <span class="info-label">Applied Date</span><br>
                            <span class="info-value">${loan.applicationDate}</span>
                        </div>
                    </div>

                    <div class="row g-4 mt-2">
                        <div class="col-md-6">
                            <div class="p-3 border rounded bg-white">
                                <p class="info-label mb-1">Loan Category</p>
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-tag-fill text-primary me-2"></i>
                                    <span class="info-value">${loan.loanType} Loan</span>
                                </div>
                            </div>
                        </div>

                        <div class="col-md-6">
                            <div class="p-3 border rounded bg-white">
                                <p class="info-label mb-1">Total Requested Amount</p>
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-currency-dollar text-success me-2"></i>
                                    <span class="info-value text-success fs-4">
                                        <fmt:formatNumber value="${loan.loanAmount}" type="currency" currencySymbol="$" />
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div class="col-12">
                            <div class="p-3 border rounded bg-white">
                                <p class="info-label mb-1">Applicant Reference</p>
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-person-circle text-secondary me-2"></i>
                                    <span class="info-value">${loan.customer.userName}</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <hr class="my-5">

                    <div class="text-center">
                        <c:choose>
                            <c:when test="${loan.status == 'APPROVED'}">
                                <p class="text-muted mb-4 small">Proceed below to view your monthly installment breakdown and make payments.</p>
                                <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${loan.applicationId}"
                                   class="btn btn-primary btn-lg px-5 py-3 rounded-pill shadow-sm">
                                    <i class="bi bi-calendar-range me-2"></i> View EMI Schedule
                                </a>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-info d-inline-block px-4">
                                    <i class="bi bi-hourglass-split me-2"></i>
                                    EMI Schedule will be available once the loan is <strong>APPROVED</strong>.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <div class="text-center mt-4">
                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-link text-secondary">
                    Return to Main Dashboard
                </a>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>