<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>${title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/animate.css/4.1.1/animate.min.css"/>
    <style>
        .table-hover tbody tr:hover { background-color: #f8f9fa; transition: 0.3s; }
        .card { border-radius: 15px; overflow: hidden; }
        .badge { font-weight: 500; transition: all 0.4s ease; }
        .action-done { color: #198754; font-weight: bold; animation: fadeIn 0.5s; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="fw-bold text-dark">Officer Workdesk</h2>
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary">
            <i class="bi bi-arrow-left"></i> Back to Dashboard
        </a>
    </div>

    <div class="card shadow border-0">
        <div class="card-header bg-primary text-white py-3">
            <h5 class="mb-0 fw-bold">
                <i class="bi bi-list-check me-2"></i>${title}
            </h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light text-uppercase small">
                        <tr>
                            <th class="ps-4">Application ID</th>
                            <th>Loan Category</th>
                            <th>Requested Amount</th>
                            <th>Applied Date</th>
                            <th>Status</th>
                            <th class="text-center">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty loanList}">
                                <c:forEach items="${loanList}" var="loan">
                                    <tr id="row-${loan.applicationId}">
                                        <td class="ps-4">
                                            <span class="badge bg-secondary-subtle text-secondary">#${loan.applicationId}</span>
                                        </td>

                                        <td>
                                            <div class="fw-bold">${loan.loanType}</div>
                                        </td>

                                        <td class="fw-bold text-success">
                                            $${loan.loanAmount}
                                        </td>

                                        <td class="text-muted">
                                            ${loan.applicationDate}
                                        </td>

                                        <td id="status-container-${loan.applicationId}">
                                            <span id="badge-${loan.applicationId}" class="badge rounded-pill bg-warning text-dark px-3">
                                                ${loan.status}
                                            </span>
                                        </td>

                                        <td class="text-center" id="action-container-${loan.applicationId}">
                                            <div class="d-flex justify-content-center gap-2">
                                                <button type="button"
                                                        onclick="handleAction(${loan.applicationId}, 'APPROVE')"
                                                        class="btn btn-sm btn-success px-3 shadow-sm">
                                                    <i class="bi bi-check-lg"></i> Approve
                                                </button>

                                                <button type="button"
                                                        onclick="handleAction(${loan.applicationId}, 'REJECT')"
                                                        class="btn btn-sm btn-outline-danger px-3 shadow-sm">
                                                    <i class="bi bi-x-lg"></i> Reject
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center py-5 text-muted">
                                        <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                                        No pending applications found in this queue.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
function handleAction(loanId, actionType) {
    // 1. Prepare data
    const params = new URLSearchParams();
    params.append('id', loanId);
    params.append('action', actionType);

    // 2. Execute AJAX call to the controller
    fetch('${pageContext.request.contextPath}/officer/updateStatus', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params
    })
    .then(response => {
        if (response.ok) {
            updateUI(loanId, actionType);
        } else {
            alert("Failed to update status. Please check server logs.");
        }
    })
    .catch(error => console.error('Error:', error));
}

function updateUI(id, action) {
    const badge = document.getElementById('badge-' + id);
    const actionContainer = document.getElementById('action-container-' + id);
    const row = document.getElementById('row-' + id);

    if (action === 'APPROVE') {
        // Immediate visual change: Status turns Green with a Tick
        badge.className = "badge rounded-pill bg-success px-3 animate__animated animate__flipInX";
        badge.innerHTML = '<i class="bi bi-check-circle-fill me-1"></i> ACTIVE';

        // Action buttons turn into a "Done" tick mark
        actionContainer.innerHTML = '<div class="action-done animate__animated animate__zoomIn">' +
                                    '<i class="bi bi-check2-all fs-4"></i> Approved</div>';

        // Optional: Soften the row color to show it's processed
        row.style.transition = "background-color 1s";
        row.style.backgroundColor = "#f0fff4";
    } else {
        // Immediate visual change: Status turns Red
        badge.className = "badge rounded-pill bg-danger px-3 animate__animated animate__flipInX";
        badge.innerHTML = '<i class="bi bi-x-circle-fill me-1"></i> REJECTED';

        actionContainer.innerHTML = '<div class="text-danger fw-bold animate__animated animate__zoomIn">Rejected</div>';
        row.style.backgroundColor = "#fff5f5";
    }
}
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>