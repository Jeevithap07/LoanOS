<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <title>Application History | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.2/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://cdn.datatables.net/1.13.6/css/dataTables.bootstrap5.min.css">
    <style>
        :root { --brand-blue: #1a73e8; --gray-light: #e0e0e0; }
        body { background-color: #f8f9fa; }
        .table-card { background: white; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.08); overflow: hidden; border: 1px solid #eee; }

        .status-PENDING { color: #856404; background-color: #fff3cd; }
        .status-APPROVED { color: #0f5132; background-color: #d1e7dd; }
        .status-REJECTED { color: #842029; background-color: #f8d7da; }
        .status-CLOSED { color: #055160; background-color: #cff4fc; border: 1px solid #b6effb; }

        .badge-status { padding: 0.5em 1em; border-radius: 50px; font-weight: 600; text-transform: uppercase; font-size: 0.72rem; min-width: 95px; display: inline-block; }

        .stepper-wrapper { display: flex; justify-content: space-between; margin-top: 2rem; position: relative; }
        .stepper-wrapper::before { content: ""; position: absolute; top: 25px; left: 0; right: 0; height: 3px; background: var(--gray-light); z-index: 1; }
        .stepper-item { position: relative; display: flex; flex-direction: column; align-items: center; flex: 1; z-index: 2; }
        .step-counter { width: 50px; height: 50px; display: flex; align-items: center; justify-content: center; border-radius: 50%; background: white; border: 3px solid var(--gray-light); margin-bottom: 8px; font-size: 1.2rem; transition: all 0.3s; color: #adb5bd; }
        .step-name { font-size: 0.8rem; font-weight: 600; color: #6c757d; }

        .stepper-item.completed .step-counter { background-color: var(--brand-blue); border-color: var(--brand-blue); color: white; }
        .stepper-item.completed .step-name { color: var(--brand-blue); }
        .stepper-item.active .step-counter { border-color: var(--brand-blue); color: var(--brand-blue); box-shadow: 0 0 0 4px rgba(26, 115, 232, 0.15); }
        .stepper-item.rejected .step-counter { background-color: #dc3545; border-color: #dc3545; color: white; }
        .stepper-item.rejected .step-name { color: #dc3545; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="text-center mb-5">
        <h2 class="fw-bold text-dark">My Loan Applications</h2>
        <p class="text-muted">Real-time tracking of your financial requests</p>
    </div>

    <div class="table-card p-4">
        <table id="applicationsTable" class="table table-hover align-middle">
            <thead class="table-light">
                <tr>
                    <th>App ID</th>
                    <th>Loan Type</th>
                    <th>Amount</th>
                    <th>Date Applied</th>
                    <th class="text-center">Current Status</th>
                    <th class="text-center">Action</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${applications}" var="app">
                    <tr>
                        <td class="fw-bold text-primary">#${app.applicationId}</td>
                        <td class="fw-semibold">${app.loanType}</td>
                        <td class="fw-bold text-dark">₹ <fmt:formatNumber value="${app.loanAmount}" minFractionDigits="2" /></td>
                        <td class="text-secondary">${app.applicationDate}</td>
                        <td class="text-center">
                            <span class="badge badge-status status-${app.status}">${app.status}</span>
                        </td>
                        <td class="text-center">
                            <button class="btn btn-sm btn-outline-primary px-3 fw-bold"
                                    onclick="showStatusTracker('${app.applicationId}', '${app.status}')">
                                <i class="bi bi-eye-fill me-1"></i> VIEW STATUS
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="text-center mt-5">
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary px-4 shadow-sm">
            <i class="bi bi-house-door me-2"></i>Back to Dashboard
        </a>
    </div>
</div>

<div class="modal fade" id="statusModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg">
            <div class="modal-header">
                <h5 class="modal-title fw-bold" id="modalTitle">Application ID: #---</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body p-5">
                <div class="stepper-wrapper">
                    <div class="stepper-item" id="step-applied">
                        <div class="step-counter"><i class="bi bi-file-earmark-check"></i></div>
                        <div class="step-name">Applied</div>
                    </div>
                    <div class="stepper-item" id="step-pending">
                        <div class="step-counter"><i class="bi bi-clock-history"></i></div>
                        <div class="step-name">Pending</div>
                    </div>
                    <div class="stepper-item" id="step-decision">
                        <div class="step-counter" id="decisionIcon"><i class="bi bi-check-lg"></i></div>
                        <div class="step-name" id="decisionLabel">Approved</div>
                    </div>
                    <div class="stepper-item" id="step-disbursed">
                        <div class="step-counter"><i class="bi bi-cash-stack"></i></div>
                        <div class="step-name">Disbursed</div>
                    </div>
                    <div class="stepper-item" id="step-active">
                        <div class="step-counter"><i class="bi bi-activity"></i></div>
                        <div class="step-name">Active</div>
                    </div>
                    <div class="stepper-item" id="step-closed">
                        <div class="step-counter"><i class="bi bi-hand-thumbs-up-fill"></i></div>
                        <div class="step-name">Closed</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/dataTables.bootstrap5.min.js"></script>

<script>
    $(document).ready(function() {
        $('#applicationsTable').DataTable({
            "order": [[0, "desc"]],
            "pageLength": 10,
            "language": { "search": "Filter:" }
        });
    });

    function showStatusTracker(appId, status) {
        $("#modalTitle").text("Application Status: #" + appId);
        $(".stepper-item").removeClass("completed active rejected");
        $("#decisionLabel").text("Approved/Rejected");
        $("#decisionIcon").html('<i class="bi bi-check-lg"></i>');

        $("#step-applied").addClass("completed");

        if (status === "PENDING") {
            $("#step-pending").addClass("active");
        }
        else if (status === "APPROVED") {
            $("#step-pending").addClass("completed");
            $("#step-decision").addClass("completed");
            $("#decisionLabel").text("Approved");
            $("#step-disbursed").addClass("active");
        }
        else if (status === "REJECTED") {
            $("#step-pending").addClass("completed");
            $("#step-decision").addClass("rejected");
            $("#decisionLabel").text("Rejected");
            $("#decisionIcon").html('<i class="bi bi-x-lg"></i>');
        }
        else if (status === "CLOSED") {
            $(".stepper-item").addClass("completed");
            $("#decisionLabel").text("Approved");
        }
        else if (status === "ACTIVE" || status === "DISBURSED") {
            $("#step-pending").addClass("completed");
            $("#step-decision").addClass("completed");
            $("#decisionLabel").text("Approved");
            $("#step-disbursed").addClass("completed");
            $("#step-active").addClass("active");
        }

        const myModal = new bootstrap.Modal(document.getElementById('statusModal'));
        myModal.show();
    }
</script>
</body>
</html>