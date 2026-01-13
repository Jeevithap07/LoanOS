<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Credit Assessment | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">

    <style>
        body { background: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .card { border-radius: 15px; }
        .card-header { border-radius: 15px 15px 0 0 !important; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow-lg border-0">
                <div class="card-header bg-primary text-white text-center py-3">
                    <h4 class="mb-0">Your Credit Assessment</h4>
                </div>
                <div class="card-body text-center p-5">
                    <c:choose>
                        <c:when test="${not empty report && report.creditScore > 0}">
                            <h1 class="display-1 fw-bold text-primary">${report.creditScore}</h1>
                            <p class="fs-4 text-muted">Numerical Score</p>
                            <hr>
                            <div class="mt-4">
                                <h5 class="text-secondary">Risk Category:</h5>
                                <span class="badge rounded-pill fs-5
                                    ${report.riskLevel == 'LOW' ? 'bg-success' :
                                      (report.riskLevel == 'MEDIUM' ? 'bg-warning text-dark' : 'bg-danger')}">
                                    ${report.riskLevel}
                                </span>
                            </div>

                            <div class="mt-4">
                                <a href="${pageContext.request.contextPath}/officer/credit/download-report/${report.customerId}"
                                   class="btn btn-primary">
                                    <i class="bi bi-file-earmark-pdf"></i> Download Official PDF
                                </a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="py-4">
                                <i class="bi bi-hourglass-split display-4 text-info"></i>
                                <div class="alert alert-info mt-3">
                                    Your credit evaluation is currently in progress.
                                    Our Loan Officers are reviewing your profile.
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary mt-5">
                        <i class="bi bi-arrow-left"></i> Back to Dashboard
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>