<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>


<!DOCTYPE html>
<html>
<head>
    <title>Application Details | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">
<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-primary text-white d-flex justify-content-between align-items-center">
                    <h5 class="mb-0">Application #${app.applicationId}</h5>
                    <c:choose>
                        <c:when test="${app.status == 'CLOSED'}">
                            <span class="badge bg-secondary text-white">CLOSED</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-light text-primary">${app.status}</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="card-body p-4">
                    <div class="mb-3">
                        <label class="text-muted small fw-bold text-uppercase">Loan Type</label>
                        <p class="fs-5 fw-semibold">${app.loanType}</p>
                    </div>
                    <div class="mb-3">
                        <label class="text-muted small fw-bold text-uppercase">Principal Amount</label>
                        <p class="fs-5 fw-bold text-success">₹ <fmt:formatNumber value="${app.loanAmount}"/></p>
                    </div>
                    <div class="mb-3">
                        <label class="text-muted small fw-bold text-uppercase">Submission Date</label>
                        <p class="fs-6">${app.applicationDate}</p>
                    </div>
                </div>
                <div class="card-footer bg-white border-0 pb-4">
                    <a href="${pageContext.request.contextPath}/api/customer/status" class="btn btn-secondary w-100">
                        <i class="bi bi-arrow-left"></i> Back to My Applications
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>