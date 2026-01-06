<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="header.jsp" %>

<!DOCTYPE html>
<html>
<head>
    <title>Application History | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <link rel="stylesheet" href="https://cdn.datatables.net/1.13.6/css/dataTables.bootstrap5.min.css">
    <style>
        .table-card { background: white; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); overflow: hidden; }
        .status-PENDING { color: #856404; background-color: #fff3cd; }
        .status-APPROVED { color: #0f5132; background-color: #d1e7dd; }
        .badge-status { padding: 0.5em 1em; border-radius: 50px; font-weight: 600; text-transform: uppercase; font-size: 0.75rem; }
        .bottom-nav { margin-top: 3rem; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="text-center mb-4">
        <h2 class="fw-bold"><i class="bi bi-list-task me-2 text-primary"></i>My Loan Applications</h2>
        <p class="text-muted">Detailed history of your submitted loan requests</p>
    </div>

    <div class="table-card p-4">
        <table id="applicationsTable" class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th>App ID</th>
                    <th>Loan Type</th>
                    <th>Amount</th>
                    <th>Date Applied</th>
                    <th class="text-center">Status</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${applications}" var="app">
                    <tr>
                        <td class="fw-bold text-primary">#${app.applicationId}</td>
                        <td class="fw-semibold">${app.loanType}</td>
                        <td class="fw-bold">₹ <fmt:formatNumber value="${app.loanAmount}" minFractionDigits="2" /></td>
                        <td>${app.applicationDate}</td>
                        <td class="text-center">
                            <span class="badge badge-status status-${app.status}">${app.status}</span>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="row bottom-nav">
        <div class="col-12 text-center">
            <hr class="w-25 mx-auto mb-4 opacity-10">
            <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary btn-lg px-5 shadow-sm">
                <i class="bi bi-house-door me-2"></i>Back to Dashboard
            </a>
        </div>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/dataTables.bootstrap5.min.js"></script>
<script>
    $(document).ready(function() {
        $('#applicationsTable').DataTable({
            "order": [[0, "desc"]],
            "pageLength": 10,
            "language": {
                "search": "Filter Applications:"
            }
        });
    });
</script>
</body>
</html>