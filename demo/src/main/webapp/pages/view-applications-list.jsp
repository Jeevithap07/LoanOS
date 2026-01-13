<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>


<!DOCTYPE html>
<html>
<head>
    <title>Customer Applications | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        .page-header { background: white; padding: 2rem; border-radius: 15px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); margin-bottom: 2rem; }
        .table-card { background: white; border-radius: 15px; padding: 1.5rem; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
        .status-badge { width: 120px; display: inline-block; text-align: center; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="page-header d-flex justify-content-between align-items-center">
        <div>
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-1">
                    <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/officer/credit/evaluations">Risk Desk</a></li>
                    <li class="breadcrumb-item active">Applications</li>
                </ol>
            </nav>
            <h2 class="fw-bold mb-0">Applications for Customer CU-${customerId}</h2>
        </div>
        <a href="${pageContext.request.contextPath}/officer/credit/evaluations" class="btn btn-secondary">
            <i class="bi bi-arrow-left me-1"></i> Back to Queue
        </a>
    </div>

    <div class="table-card">
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead class="table-light">
                    <tr class="text-uppercase small fw-bold">
                        <th>App ID</th>
                        <th>Applied Date</th>
                        <th>Loan Amount</th>
                        <th>Loan Type</th>
                        <th class="text-center">Current Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${applications}" var="app">
                        <tr>
                            <td class="fw-bold text-primary">#APP-${app.applicationId}</td>
                            <td>${app.applicationDate}</td>
                            <td class="fw-bold">
                                ₹<fmt:formatNumber value="${app.loanAmount}" minFractionDigits="2" />
                            </td>
                            <td>
                                <span class="badge bg-info-subtle text-info border border-info-subtle px-3">
                                    ${app.loanType}
                                </span>
                            </td>
                            <td class="text-center">
                                <c:choose>
                                    <%-- 1. Check if application is PENDING --%>
                                    <c:when test="${app.status == 'PENDING'}">
                                        <span class="badge bg-warning text-dark px-3 py-2 status-badge">PENDING</span>
                                    </c:when>

                                    <%-- 2. Check if application is REJECTED --%>
                                    <c:when test="${app.status == 'REJECTED'}">
                                        <span class="badge bg-danger px-3 py-2 status-badge">REJECTED</span>
                                    </c:when>

                                    <%-- 3. Logical Check for APPROVED Applications --%>
                                    <c:when test="${app.status == 'APPROVED'}">
                                        <c:choose>
                                            <%-- CASE A: Approved but money NOT yet disbursed --%>
                                            <c:when test="${undisbursedLoanIds.contains(app.applicationId)}">
                                                <span class="badge bg-primary px-3 py-2 status-badge">
                                                    <i class="bi bi-hourglass-split me-1"></i> APPROVED
                                                </span>
                                            </c:when>

                                            <%-- CASE B: Approved, Disbursed, AND fully paid back --%>
                                            <c:when test="${closedLoanIds.contains(app.applicationId)}">
                                                <span class="badge bg-dark px-3 py-2 status-badge">
                                                    <i class="bi bi-check2-all me-1"></i> CLOSED
                                                </span>
                                            </c:when>

                                            <%-- CASE C: Approved and Disbursed (The Active phase) --%>
                                            <c:otherwise>
                                                <span class="badge bg-success px-3 py-2 status-badge">
                                                    <i class="bi bi-graph-up-arrow me-1"></i> ACTIVE
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="badge bg-secondary px-3 py-2 status-badge">${app.status}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty applications}">
                        <tr>
                            <td colspan="5" class="text-center py-5 text-muted">
                                <i class="bi bi-folder-x fs-1 d-block mb-2"></i>
                                No loan applications found for this customer.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>