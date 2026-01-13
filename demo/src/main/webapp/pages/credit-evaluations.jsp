<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Credit Evaluation Queue | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap-icons/1.11.3/font/bootstrap-icons.min.css">

    <style>
        body { background-color: #f8f9fa; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .table-container { background: white; border-radius: 15px; padding: 2rem; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
        .badge-low { background-color: #d1e7dd; color: #0f5132; border: 1px solid #badbcc; }
        .badge-medium { background-color: #fff3cd; color: #664d03; border: 1px solid #ffecb5; }
        .badge-high { background-color: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
        .section-header { border-left: 5px solid #198754; padding-left: 15px; margin-bottom: 1.5rem; }
        .btn-action { transition: all 0.2s; }
        .btn-action:hover { transform: translateY(-2px); box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        .search-box { max-width: 300px; }
    </style>
</head>
<body>

<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="fw-bold text-dark">Risk Assessment Desk</h2>
            <p class="text-muted">Review generated credit scores and customer risk levels</p>
        </div>
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary shadow-sm">
            <i class="bi bi-arrow-left"></i> Back to Dashboard
        </a>
    </div>

    <div class="table-container">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div class="section-header mb-0">
                <h4 class="fw-bold text-success">Active Credit Reports</h4>
                <small class="text-muted">Official scoring for all registered customers</small>
            </div>

            <div class="search-box input-group">
                <span class="input-group-text bg-white border-end-0"><i class="bi bi-search"></i></span>
                <input type="text" id="customerSearch" class="form-control border-start-0" placeholder="Search Customer ID..." onkeyup="filterTable()">
            </div>
        </div>

        <div class="table-responsive">
            <table class="table table-hover align-middle" id="reportsTable">
                <thead class="table-light text-uppercase small">
                    <tr>
                        <th class="ps-3">Report ID</th>
                        <th>Customer ID</th>
                        <th>Credit Score</th>
                        <th>Risk Level</th>
                        <th class="text-center">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${reports}" var="report">
                        <tr>
                            <td class="ps-3 fw-bold text-primary">#RE-${report.reportId}</td>
                            <td>
                                <span class="badge bg-secondary-subtle text-secondary px-2">CU-${report.customerId}</span>
                            </td>
                            <td class="fw-bold fs-5">${report.creditScore}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${report.riskLevel == 'LOW'}">
                                        <span class="badge badge-low px-3 py-2 w-75">LOW</span>
                                    </c:when>
                                    <c:when test="${report.riskLevel == 'MEDIUM'}">
                                        <span class="badge badge-medium px-3 py-2 w-75">MEDIUM</span>
                                    </c:when>
                                    <c:when test="${report.riskLevel == 'HIGH'}">
                                        <span class="badge badge-high px-3 py-2 w-75">HIGH</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-secondary px-3 py-2 w-75">${report.riskLevel}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-center">
                                <div class="d-flex justify-content-center gap-2">
                                    <button type="button" class="btn btn-sm btn-outline-primary btn-action shadow-sm" onclick="handleReevaluate(${report.customerId})">
                                        <i class="bi bi-arrow-repeat"></i>
                                    </button>

                                    <button type="button" class="btn btn-sm btn-light border btn-action shadow-sm" onclick="viewReportDetails(${report.customerId})">
                                        <i class="bi bi-file-earmark-code"></i>
                                    </button>

                                    <a href="${pageContext.request.contextPath}/officer/credit/applications/${report.customerId}" class="btn btn-sm btn-outline-info btn-action shadow-sm" title="View Details">
                                        <i class="bi bi-eye"></i>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/officer/credit/download-report/${report.customerId}" class="btn btn-sm btn-outline-danger btn-action shadow-sm" title="Download PDF">
                                        <i class="bi bi-file-pdf"></i>
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty reports}">
                        <tr>
                            <td colspan="5" class="text-center py-5 text-muted">
                                <i class="bi bi-clipboard-x fs-1 d-block mb-2"></i> No credit reports found.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

<script>
    const contextPath = "${pageContext.request.contextPath}";

    function filterTable() {
        let input = document.getElementById("customerSearch");
        let filter = input.value.toUpperCase();
        let table = document.getElementById("reportsTable");
        let tr = table.getElementsByTagName("tr");
        for (let i = 1; i < tr.length; i++) {
            let td = tr[i].getElementsByTagName("td")[1];
            if (td) {
                let textValue = td.textContent || td.innerText;
                tr[i].style.display = textValue.toUpperCase().indexOf(filter) > -1 ? "" : "none";
            }
        }
    }

    async function handleReevaluate(customerId) {
        if (!confirm("Re-calculate score for Customer CU-" + customerId + "?")) return;
        try {
            const response = await fetch(contextPath + "/officer/credit/reevaluate/" + customerId, { method: 'POST' });
            const result = await response.json();
            if (result.success) {
                alert("Success: " + result.message + "\nNew Score: " + result.data.score);
                location.reload();
            } else {
                alert("Error: " + result.message);
            }
        } catch (error) {
            alert("Network error: Could not reach server.");
        }
    }

    async function viewReportDetails(customerId) {
        try {
            const response = await fetch(contextPath + "/officer/credit/report/" + customerId);
            const result = await response.json();
            if (result.success) {
                alert("JSON DATA RECEIVED:\n" + JSON.stringify(result.data, null, 2));
            } else {
                alert(result.message);
            }
        } catch (error) {
            alert("Error fetching JSON details.");
        }
    }
</script>
</body>
</html>