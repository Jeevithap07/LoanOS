<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<!DOCTYPE html>
<html>
<head>
    <title>Update Application | LoanOS Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        .update-card { border: none; border-radius: 12px; }
        .bg-custom-gradient { background: linear-gradient(135deg, #0d6efd 0%, #0a58ca 100%); }
        .form-label { font-weight: 600; color: #495057; }
        .btn-update { padding: 0.8rem; font-weight: 600; border-radius: 8px; }
        .table-card { border-radius: 12px; overflow: hidden; border: none; }
        .badge-rejected { background-color: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-lg-10">

            <%-- Alert Messages --%>
            <c:if test="${not empty error}">
                <div class="alert alert-danger shadow-sm mb-4 border-0 d-flex align-items-center">
                    <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                    <div>${error}</div>
                </div>
            </c:if>

            <%-- STEP 1: TABLE VIEW --%>
            <c:if test="${empty selectedAppId}">
                <div class="card table-card shadow-lg">
                    <div class="card-header bg-dark text-white py-3 d-flex justify-content-between align-items-center">
                        <h4 class="mb-0 fw-bold">
                            <i class="bi bi-arrow-repeat me-2"></i> Rejected Applications
                        </h4>
                        <span class="badge bg-light text-dark">${rejectedApps.size()} Found</span>
                    </div>
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th class="ps-4">App ID</th>
                                        <th>Loan Type</th>
                                        <th>Amount</th>
                                        <th>Date Applied</th>
                                        <th>Current Status</th>
                                        <th class="text-center">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${rejectedApps}" var="app">
                                        <tr>
                                            <td class="ps-4 fw-bold">#${app.applicationId}</td>
                                            <td>${app.loanType}</td>
                                            <td class="fw-semibold text-dark">$${app.loanAmount}</td>
                                            <td class="text-muted">${app.applicationDate}</td>
                                            <td>
                                                <span class="badge badge-rejected px-3 py-2">
                                                    <i class="bi bi-x-circle-fill me-1"></i> ${app.status}
                                                </span>
                                            </td>
                                            <td class="text-center">
                                                <a href="?selectedId=${app.applicationId}" class="btn btn-primary btn-sm px-4">
                                                    Update <i class="bi bi-chevron-right ms-1"></i>
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>

                                    <c:if test="${empty rejectedApps}">
                                        <tr>
                                            <td colspan="6" class="text-center py-5">
                                                <h5 class="text-muted">No Rejected Applications found.</h5>
                                                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-primary btn-sm mt-2">Return to Dashboard</a>
                                            </td>
                                        </tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </c:if>

            <%-- STEP 2: FORM VIEW --%>
            <c:if test="${not empty selectedAppId}">
                <div class="card update-card shadow-lg mx-auto" style="max-width: 550px;">
                    <div class="card-header bg-custom-gradient text-white py-3">
                        <h4 class="mb-0 fw-bold text-center">
                            Modify Application #${selectedAppId}
                        </h4>
                    </div>

                    <div class="card-body p-4">
                        <p class="text-muted text-center mb-4">You are resubmitting this loan. The submission date will be updated to today.</p>

                        <form action="${pageContext.request.contextPath}/api/application/update" method="post">
                            <input type="hidden" name="applicationId" value="${selectedAppId}">

                            <div class="mb-3">
                                <label class="form-label text-secondary small text-uppercase">Revised Loan Amount</label>
                                <div class="input-group input-group-lg">
                                    <span class="input-group-text bg-white text-success fw-bold">$</span>
                                    <input type="number" step="0.01" name="loanAmount" class="form-control" placeholder="0.00" required>
                                </div>
                            </div>

                            <div class="mb-4">
                                <label class="form-label text-secondary small text-uppercase">New Loan Type</label>
                                <select name="loanType" class="form-select form-select-lg" required>
                                    <option value="" disabled selected>Choose a category...</option>
                                    <option value="Home">Home Loan</option>
                                    <option value="Personal">Personal Loan</option>
                                    <option value="Vehicle">Vehicle Loan</option>
                                </select>
                            </div>

                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-primary btn-update shadow">
                                    Submit & Update Date
                                </button>
                                <a href="${pageContext.request.contextPath}/api/application/edit" class="btn btn-light text-secondary border">
                                    Cancel
                                </a>
                            </div>
                        </form>
                    </div>
                    <div class="card-footer bg-light border-0 py-3 text-center">
                        <span class="text-muted small">The application date will refresh to <b><c:out value="<%= java.time.LocalDate.now() %>" /></b></span>
                    </div>
                </div>
            </c:if>

        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>