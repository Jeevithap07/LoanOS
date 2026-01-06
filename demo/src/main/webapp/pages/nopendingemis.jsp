<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>No Pending Payments | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">
    <div class="container py-5 text-center">
        <div class="card shadow-sm border-0 mx-auto" style="max-width: 500px; border-radius: 20px;">
            <div class="card-body p-5">
                <div class="mb-4">
                    <i class="bi bi-check-circle-fill text-success" style="font-size: 4rem;"></i>
                </div>
                <h3 class="fw-bold">All Caught Up!</h3>
                <p class="text-muted">There are no pending or upcoming EMIs for Loan ID: #${loanId}. Your account is currently in good standing.</p>
                <div class="d-grid gap-2 mt-4">
                    <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
                        <i class="bi bi-arrow-left"></i> Back to Dashboard
                    </a>
                    <a href="${pageContext.request.contextPath}/api/loan/history?loanId=${loanId}" class="btn btn-outline-secondary">View Payment History</a>
                </div>
            </div>
        </div>
    </div>
</body>
</html>