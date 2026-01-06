<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>EMI Schedule</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="mb-0 fw-bold text-primary">Upcoming EMI Schedule</h2>
            <p class="text-muted">Active Loan ID: <strong>${currentLoanId}</strong></p>
        </div>
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
            <i class="bi bi-house-door"></i> Back to Dashboard
        </a>
    </div>

    <div class="card shadow border-0">
        <div class="card-header bg-white py-3">
            <h5 class="mb-0 text-secondary">Pending Installments</h5>
        </div>
        <div class="card-body p-0">
            <table class="table table-hover mb-0">
                <thead class="table-light">
                    <tr>
                        <th class="ps-4">Due Date</th>
                        <th>Amount Due</th>
                        <th>Status</th>
                        <th class="text-center">Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                                            <c:when test="${not empty scheduleList}">
                                                <c:forEach items="${scheduleList}" var="item">
                                                    <tr>
                                                        <td class="ps-4 font-monospace">${item.dueDate}</td>
                                                        <td class="fw-bold text-dark">
                                                            $<fmt:formatNumber value="${item.emiAmount}" minFractionDigits="2" />
                                                        </td>
                                                        <td>
                                                            <span class="badge rounded-pill bg-warning text-dark px-3">
                                                                ${item.paymentStatus}
                                                            </span>
                                                        </td>
                                                        <td class="text-center">
                                                            <a href="${pageContext.request.contextPath}/api/loan/paymentForm?loanId=${currentLoanId}&amount=${item.emiAmount}"
                                                               class="btn btn-success btn-sm px-4">
                                                                Pay Now
                                                            </a>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <tr>
                                                    <td colspan="4" class="text-center py-5">
                                                        <div class="text-muted">
                                                            <i class="bi bi-check-circle-fill text-success fs-1"></i>
                                                            <p class="mt-2">No pending EMIs found. All installments for this loan are clear!</p>
                                                            <a href="${pageContext.request.contextPath}/api/loan/history?loanId=${currentLoanId}" class="btn btn-outline-primary">View History</a>
                                                        </div>
                                                    </td>
                                                </tr>
                                            </c:otherwise>
                                        </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>