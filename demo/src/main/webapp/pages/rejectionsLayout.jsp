<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <title>${title} | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">

    <style>
        body { background: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .table thead th { border-top: none; }
        .card { overflow: hidden; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="fw-bold text-dark mb-0">${title}</h2>
            <p class="text-muted">Reviewing all denied loan requests across the system.</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary shadow-sm">
                <i class="bi bi-house-door me-2"></i>Back to Dashboard
            </a>
        </div>
    </div>

    <div class="card shadow border-0" style="border-radius: 15px;">
        <div class="card-header bg-danger text-white py-3">
            <h5 class="mb-0 fw-bold"><i class="bi bi-x-octagon-fill me-2"></i>Application History</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light text-uppercase small">
                        <tr>
                            <th class="ps-4">Application ID</th>
                            <th>Customer</th>
                            <th>Loan Type</th>
                            <th>Amount</th>
                            <th>Applied Date</th>
                            <th class="text-center">Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${loanList}" var="loan">
                            <tr>
                                <td class="ps-4 text-primary fw-bold">#${loan.applicationId}</td>

                                <td>
                                    <c:choose>
                                        <c:when test="${not empty loan.customer}">
                                            <div class="fw-bold text-dark">${loan.customer.userName}</div>
                                            <small class="text-muted">ID: ${loan.customer.userId}</small>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted fst-italic">Unknown Customer</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>${loan.loanType}</td>

                                <td class="fw-bold text-danger">₹${loan.loanAmount}</td>

                                <td class="text-muted">${loan.applicationDate}</td>

                                <td class="text-center">
                                    <span class="badge rounded-pill bg-danger px-3 py-2">
                                        <i class="bi bi-file-earmark-x me-1"></i> ${loan.status}
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty loanList}">
                            <tr>
                                <td colspan="6" class="text-center py-5 text-muted">
                                    <i class="bi bi-clipboard-x fs-1 d-block mb-2"></i>
                                    No rejected applications found in history.
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>