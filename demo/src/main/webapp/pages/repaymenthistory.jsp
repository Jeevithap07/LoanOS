<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Repayment History | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">
<div class="container mt-5">
    <h2 class="fw-bold text-primary mb-4">Repayment History (Loan ID: ${currentLoanId})</h2>

    <div class="card shadow border-0">
        <div class="card-body p-0">
            <table class="table table-hover mb-0">
                <thead class="table-dark">
                    <tr>
                        <th class="ps-4">Payment Date</th>
                        <th>Transaction ID</th>
                        <th>Amount Paid</th>
                        <th>Method</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty historyList}">
                            <c:forEach items="${historyList}" var="h">
                                <tr>
                                    <td class="ps-4">${h.actualPaymentDate}</td>
                                    <td class="text-muted small">${h.transactionId}</td>
                                    <td class="fw-bold">
                                        ₹<fmt:formatNumber value="${h.emiAmount}" minFractionDigits="2" />
                                    </td>
                                    <td><span class="text-uppercase small">${h.paymentMode}</span></td>
                                    <td><span class="badge bg-success px-3">PAID</span></td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr>
                                <td colspan="5" class="text-center py-5 text-muted">
                                    <i class="bi bi-info-circle fs-2"></i>
                                    <p class="mt-2">No repayment history found for this loan.</p>
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

    <div class="mt-4">
        <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${currentLoanId}&view=history" class="btn btn-outline-primary">
            <i class="bi bi-calendar3"></i> View Upcoming Schedule
        </a>
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary ms-2">
            <i class="bi bi-house-door"></i> Back to Dashboard
        </a>
    </div>
</div>
</body>
</html>