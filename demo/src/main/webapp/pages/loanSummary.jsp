<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Applied Loans</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; }
        .card { border-radius: 15px; border: none; }
        .table thead { background-color: #212529; color: white; }
        .badge-pending { background-color: #ffc107; color: #000; }
        .badge-approved { background-color: #198754; color: #fff; }
        .badge-rejected { background-color: #dc3545; color: #fff; }
    </style>
</head>
<body>

<div class="container py-5">
    <div class="row mb-4">
        <div class="col">
            <h2 class="fw-bold">My Loan Applications</h2>
            <p class="text-muted">Select a loan record below to view its specific EMI repayment schedule.</p>
        </div>
        <div class="col-auto">
            <a href="${pageContext.request.contextPath}/api/support/help" class="btn btn-outline-secondary">Help Desk</a>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                        <tr>
                            <th class="ps-4">Application ID</th>
                            <th>Loan Type</th>
                            <th>Amount</th>
                            <th>Date Applied</th>
                            <th>Status</th>
                            <th class="text-center">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty userLoans}">
                                <c:forEach items="${userLoans}" var="loan">
                                    <tr>
                                        <td class="ps-4 fw-bold">#${loan.applicationId}</td>
                                        <td>
                                            <span class="badge rounded-pill bg-light text-dark border">
                                                ${loan.loanType}
                                            </span>
                                        </td>
                                        <td class="fw-semibold">
                                            $<fmt:formatNumber value="${loan.loanAmount}" minFractionDigits="2"/>
                                        </td>
                                        <td>${loan.applicationDate}</td>
                                        <td>
                                            <span class="badge ${loan.status == 'APPROVED' ? 'badge-approved' : (loan.status == 'REJECTED' ? 'badge-rejected' : 'badge-pending')}">
                                                ${loan.status}
                                            </span>
                                        </td>
                                        <td class="text-center">
                                            <a href="${pageContext.request.contextPath}/api/loan/details?loanId=${loan.applicationId}"
                                               class="btn btn-primary btn-sm">View Details</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center py-5 text-muted">
                                        No loan applications found. <br>
                                        <a href="loanapplication.jsp" class="btn btn-link mt-2">Apply for a Loan now</a>
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="mt-4">
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
            &larr; Back to Dashboard
        </a>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>