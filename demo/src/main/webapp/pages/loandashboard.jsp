<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<!DOCTYPE html>
<html>
<head>
    <title>Dashboard | LoanOS Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .dashboard-card { transition: transform 0.2s, box-shadow 0.2s; border: none; border-radius: 12px; height: 100%; }
        .dashboard-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1) !important; }
        .icon-box { width: 50px; height: 50px; display: flex; align-items: center; justify-content: center; border-radius: 10px; margin-bottom: 1rem; }
    </style>
</head>
<body class="bg-light">

<div class="container py-4">
    <div class="welcome-section bg-white shadow-sm rounded-3 mb-5 p-4 border-start border-primary border-5">
        <h2 class="fw-bold">Hello, ${sessionScope.loggedInUser.userName}!</h2>
        <p class="text-muted">Role: ${sessionScope.loggedInUser.role}</p>
    </div>

    <div class="row g-4">
        <%-- CUSTOMER VIEW --%>
        <c:if test="${sessionScope.loggedInUser.role == 'CUSTOMER'}">
            <div class="col-md-4">
                <div class="card dashboard-card shadow-sm">
                    <div class="card-body">
                        <div class="icon-box bg-info-subtle text-info"><i class="bi bi-calendar-check fs-4"></i></div>
                        <h5 class="fw-bold">EMI Schedule</h5>
                        <p class="text-muted small">View upcoming repayment dates.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/schedule?loanId=1" class="btn btn-outline-info w-100 mt-2">View Schedule</a>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <div class="card dashboard-card shadow-sm">
                    <div class="card-body">
                        <div class="icon-box bg-success-subtle text-success">
                            <i class="bi bi-clock-history fs-4"></i>
                        </div>
                        <h5 class="fw-bold">History</h5>
                        <p class="text-muted small">Check your past payments.</p>

                        <a href="${pageContext.request.contextPath}/api/loan/history?loanId=1"
                           class="btn btn-outline-success w-100 mt-2">
                           View History
                        </a>
                    </div>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card dashboard-card shadow-sm">
                    <div class="card-body">
                        <div class="icon-box bg-warning-subtle text-warning">
                            <i class="bi bi-file-text fs-4"></i>
                        </div>
                        <h5 class="fw-bold">Repayment Summary</h5>
                        <p class="text-muted small">Secure, Simple Repayment Download.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/downloadSummary?loanId=1"
                           class="btn btn-warning w-100 mt-2">
                           Download Now
                        </a>
                    </div>
                </div>
            </div>


        </c:if>
    </div>
</div>
</body>
</html>