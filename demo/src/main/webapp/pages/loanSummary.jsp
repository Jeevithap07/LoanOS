<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Loans - Repayment Center</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        body { background-color: #f8f9fa; }
        .card { border-radius: 15px; border: none; }
        .table thead { background-color: #212529; color: white; }
        .badge-approved { background-color: #198754; color: #fff; }
        .badge-closed { background-color: #6c757d; color: #fff; }
    </style>
</head>
<body>

<div class="container py-5">
    <div class="row mb-4">
        <div class="col">
            <h2 class="fw-bold text-primary">
                <c:choose>
                    <c:when test="${viewMode == 'history'}">Repayment History</c:when>
                    <c:when test="${viewMode == 'schedule'}">Active EMI Schedules</c:when>
                    <c:otherwise>My Loans</c:otherwise>
                </c:choose>
            </h2>
            <p class="text-muted">
                Manage your active and completed loan repayment tracking.
            </p>
        </div>
        <div class="col-auto">
             <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
                <i class="bi bi-house"></i> Dashboard
            </a>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                        <tr>
                            <th class="ps-4">App ID</th>
                            <th>Loan Type</th>
                            <th>Principal Amount</th>
                            <th>Status</th>
                            <th class="text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty userLoans}">
                                <c:forEach items="${userLoans}" var="loan">
                                    <tr>
                                        <td class="ps-4 fw-bold">#${loan.applicationId}</td>
                                        <td><span class="badge rounded-pill bg-light text-dark border">${loan.loanType}</span></td>
                                        <td class="fw-semibold text-dark">
                                            ₹<fmt:formatNumber value="${loan.loanAmount}" minFractionDigits="2"/>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${loan.status == 'CLOSED'}">
                                                    <span class="badge badge-closed">CLOSED</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <%-- Displaying the actual database status --%>
                                                    <span class="badge badge-approved">${loan.status}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-center">
                                            <div class="btn-group">
                                                <a href="${pageContext.request.contextPath}/api/loan/details?loanId=${loan.applicationId}&view=${viewMode}"
                                                   class="btn btn-outline-secondary btn-sm">Details</a>

                                                <c:choose>
                                                    <c:when test="${viewMode == 'history'}">
                                                        <a href="${pageContext.request.contextPath}/api/loan/history?loanId=${loan.applicationId}&view=${viewMode}"
                                                           class="btn btn-outline-primary btn-sm">View History</a>
                                                    </c:when>

                                                    <c:when test="${viewMode == 'schedule'}">
                                                        <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${loan.applicationId}&view=${viewMode}"
                                                           class="btn btn-info btn-sm text-white">Manage EMIs</a>
                                                    </c:when>

                                                    <c:when test="${viewMode == 'summary'}">
                                                        <a href="${pageContext.request.contextPath}/api/loan/downloadPage?loanId=${loan.applicationId}&view=${viewMode}"
                                                           class="btn btn-warning btn-sm">
                                                            <i class="bi bi-download"></i> Statement
                                                        </a>
                                                    </c:when>
                                                </c:choose>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="5" class="text-center py-5 text-muted">
                                        <i class="bi bi-info-circle fs-3 d-block mb-2"></i>
                                        No matching records found for this section.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>