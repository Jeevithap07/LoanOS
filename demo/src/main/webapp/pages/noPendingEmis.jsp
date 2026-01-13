<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Loan Status | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        .status-card { max-width: 600px; margin: 80px auto; border-radius: 20px; border: none; }
        .icon-circle {
            width: 100px; height: 100px; display: flex; align-items: center;
            justify-content: center; border-radius: 50%; margin: 0 auto 2rem;
        }
        .bg-waiting { background-color: #fff3cd; color: #856404; }
        .bg-completed { background-color: #d1e7dd; color: #0f5132; }
    </style>
</head>
<body class="bg-light">

<div class="container">
    <div class="card status-card shadow-lg">
        <div class="card-body p-5 text-center">

            <c:choose>
                <c:when test="${isSuccess}">
                    <div class="icon-circle bg-completed">
                        <i class="bi bi-check-circle-fill fs-1"></i>
                    </div>
                    <h2 class="fw-bold text-dark">Loan Fully Paid</h2>
                </c:when>
                <c:otherwise>
                    <div class="icon-circle bg-waiting">
                        <i class="bi bi-hourglass-split fs-1"></i>
                    </div>
                    <h2 class="fw-bold text-dark">Processing Application</h2>
                </c:otherwise>
            </c:choose>

            <hr class="my-4">

            <div class="alert ${isSuccess ? 'alert-success' : 'alert-warning'} border-0 py-3 mb-4">
                <i class="bi bi-info-circle me-2"></i> ${message}
            </div>

            <p class="text-muted mb-4">
                Current Status:
                <span class="badge ${isSuccess ? 'bg-success' : 'bg-warning text-dark'} px-3 py-2">
                    ${loanStatus}
                </span>
            </p>

            <div class="d-grid gap-2 d-sm-flex justify-content-sm-center">
                <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=${viewMode}" class="btn btn-primary px-4 shadow-sm">
                    <i class="bi bi-arrow-left me-2"></i>Back to List
                </a>
                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary px-4">
                    <i class="bi bi-house-door me-2"></i>Dashboard
                </a>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>