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
        .btn-lg { padding: 1rem 2.5rem; font-weight: 600; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="mb-4">
        <%-- Returns to the filtered list (Schedule, History, or Summary) correctly --%>
        <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=${viewMode}" class="btn btn-secondary shadow-sm">
            <i class="bi bi-arrow-left me-2"></i>Back to Loan List
        </a>
    </div>

    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card details-card shadow">
                <%-- Dynamic Status Banner --%>
                <div class="status-banner ${loan.status == 'APPROVED' ? 'bg-success-subtle text-success' : (loan.status == 'REJECTED' ? 'bg-danger-subtle text-danger' : 'bg-warning-subtle text-warning')}">
                    <i class="bi bi-info-circle-fill me-2"></i>
                    This Loan Application is currently <strong>${loan.status}</strong>
                </div>

                <div class="card-body p-5">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 class="fw-bold mb-0">Loan Details</h2>
                            <p class="text-muted">Application ID: #${loan.applicationId}</p>
                        </div>
                        <div class="text-end">
                            <span class="info-label">Applied Date</span>
                            <span class="info-value d-block">${loan.applicationDate}</span>
                        </div>
                    </div>

                    <div class="row g-4 mt-2">
                        <div class="col-md-6">
                            <div class="p-3 border rounded bg-white h-100">
                                <p class="info-label mb-1">Loan Category</p>
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-tag-fill text-primary me-2"></i>
                                    <span class="info-value">${loan.loanType} Loan</span>
                                </div>
                            </div>
                        </div>

                        <div class="col-md-6">
                            <div class="p-3 border rounded bg-white h-100">
                                <p class="info-label mb-1">Total Requested Amount</p>
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-currency-rupee text-success me-2"></i>
                                    <span class="info-value text-success fs-4">
                                        ₹<fmt:formatNumber value="${loan.loanAmount}" minFractionDigits="2" />
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div class="col-12">
                            <div class="p-3 border rounded bg-white">
                                <p class="info-label mb-1">Applicant Name</p>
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
                                <p class="text-muted mb-4 small">Manage your loan repayments and statements below.</p>

                                <%-- Action Logic: Redirects based on the 'viewMode' --%>
                                <c:choose>
                                    <%-- CASE: Summary Flow or History Flow -> Show History Button --%>
                                    <c:when test="${viewMode == 'history' || viewMode == 'summary'}">
                                        <div class="d-grid gap-3 d-sm-flex justify-content-sm-center">
                                            <a href="${pageContext.request.contextPath}/api/loan/history?loanId=${loan.applicationId}&view=${viewMode}"
                                               class="btn btn-primary btn-lg rounded-pill shadow-sm">
                                                <i class="bi bi-clock-history me-2"></i> View Repayment History
                                            </a>

                                            <%-- Optional: Direct Download button if in Summary mode --%>
                                            <c:if test="${viewMode == 'summary'}">
                                                <a href="${pageContext.request.contextPath}/api/loan/downloadPage?loanId=${loan.applicationId}&view=${viewMode}"
                                                   class="btn btn-warning btn-lg rounded-pill shadow-sm">
                                                    <i class="bi bi-file-earmark-pdf me-2"></i> Download Statement
                                                </a>
                                            </c:if>
                                        </div>
                                    </c:when>

                                    <%-- CASE: Schedule Flow (Default) -> Show Schedule Button --%>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${loan.applicationId}&view=${viewMode}"
                                           class="btn btn-info btn-lg px-5 py-3 rounded-pill shadow-sm text-white">
                                            <i class="bi bi-calendar-range me-2"></i> View EMI Schedule
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </c:when>

                            <%-- CASE: Pending/Rejected --%>
                            <c:otherwise>
                                <div class="alert alert-info d-inline-block px-4 border-0">
                                    <i class="bi bi-hourglass-split me-2"></i>
                                    Payment and history features will be activated once the loan is <strong>APPROVED</strong>.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <div class="text-center mt-4">
                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-link text-decoration-none text-secondary">
                    <i class="bi bi-house-door me-1"></i> Return to Main Dashboard
                </a>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>