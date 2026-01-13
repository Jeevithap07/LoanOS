<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Disbursement Management | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/animate.css/4.1.1/animate.min.css"/>

    <style>
        body { background: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .card { border-radius: 15px; overflow: hidden; }
        .table-hover tbody tr:hover { background-color: rgba(13, 202, 240, 0.05); }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">

    <%-- PENDING TABLE --%>
    <div class="card shadow border-0 mb-5">
        <div class="card-header bg-info text-white py-3">
            <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-light btn-sm float-end">
                 <i class="bi bi-house-door me-1"></i> Back to Dashboard
            </a>
            <h5 class="mb-0 fw-bold d-inline-block"><i class="bi bi-hourglass-split me-2"></i>Pending Transfers</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light text-uppercase small">
                        <tr>
                            <th class="ps-4">Loan ID</th>
                            <th>App ID</th>
                            <th>Amount</th>
                            <th class="text-center">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${loanList}" var="loan">
                            <tr>
                                <td class="ps-4 text-dark fw-bold">L-00${loan.loanId}</td>
                                <td class="text-muted small">#${loan.applicationId}</td>
                                <td><span class="badge bg-success-subtle text-success">₹${loan.approvedAmount}</span></td>
                                <td class="text-center">
                                    <form action="${pageContext.request.contextPath}/officer/executeDisbursement" method="post">
                                        <input type="hidden" name="id" value="${loan.loanId}">
                                        <div id="status-container-${loan.loanId}">
                                            <button type="button" class="btn btn-info btn-sm text-white px-3 shadow-sm"
                                                    onclick="showTickAndSubmit(this.form, '${loan.loanId}')">
                                                <i class="bi bi-send-check me-1"></i> Disburse
                                            </button>
                                        </div>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty loanList}">
                            <tr><td colspan="4" class="text-center py-5 text-muted">No pending transfers found.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <%-- RECENTLY DISBURSED TABLE --%>
    <div class="card shadow border-0">
        <div class="card-header bg-secondary text-white py-3">
            <h5 class="mb-0 fw-bold"><i class="bi bi-check-all me-2"></i>Recently Disbursed</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-striped align-middle mb-0">
                    <thead class="table-light text-uppercase small">
                        <tr>
                            <th class="ps-4">Loan ID</th>
                            <th>App ID</th>
                            <th>Amount</th>
                            <th class="text-center">Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${historyList}" var="h">
                            <tr>
                                <td class="ps-4 text-dark fw-bold">L-00${h.loanId}</td>
                                <td class="text-muted small">#${h.applicationId}</td>
                                <td><span class="badge bg-success-subtle text-success">₹${h.approvedAmount}</span></td>
                                <td class="text-center">
                                    <span class="badge bg-success px-3">
                                        <i class="bi bi-check-circle me-1"></i> DISBURSED
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty historyList}">
                            <tr><td colspan="4" class="text-center py-5 text-muted">History is currently empty.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
function showTickAndSubmit(form, loanId) {
    if (confirm("Confirm fund transfer for Loan #" + loanId + "?")) {

        // 1. Green Tick immediately
        var container = document.getElementById('status-container-' + loanId);
        container.innerHTML = '<i class="bi bi-check-circle-fill text-success fs-4 animate__animated animate__bounceIn"></i>';

        // 2. AJAX to submit the form in the background
        var formData = new FormData(form);
        fetch(form.action, {
            method: 'POST',
            body: new URLSearchParams(formData)
        })
        .then(response => {
            if (response.ok) {
                console.log("Database updated successfully");
                // 3. Wait 1.2s so they see the tick, then reload.
                setTimeout(() => { location.reload(); }, 1200);
            } else {
                alert("Error processing disbursement");
                location.reload();
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert("Server connection failed.");
        });
    }
}
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>