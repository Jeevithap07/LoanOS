<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Export Payments | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <link rel="stylesheet" href="https://cdn.datatables.net/1.13.6/css/dataTables.bootstrap5.min.css">
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-white py-3">
            <h4 class="mb-0 fw-bold"><i class="bi bi-file-earmark-pdf me-2 text-danger"></i>Select Payments for PDF Export</h4>
        </div>
        <div class="card-body">
            <div class="row g-3 mb-4 p-3 bg-light rounded-3 border">
                <div class="col-md-3">
                    <label class="form-label small fw-bold text-secondary">Sort Order</label>
                    <select id="sortOrder" class="form-select">
                        <option value="desc">Newest to Oldest</option>
                        <option value="asc">Oldest to Newest</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-bold text-secondary">Filter Column</label>
                    <select id="columnSelector" class="form-select">
                        <option value="all">All Columns</option>
                        <option value="1">Date Paid</option>
                        <option value="4">Payment Mode</option>
                        <option value="5">Transaction ID</option>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label small fw-bold text-secondary">Search Details</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
                        <input type="text" id="customSearchInput" class="form-control" placeholder="Search by ID or Date...">
                    </div>
                </div>
            </div>

            <form id="exportForm" action="${pageContext.request.contextPath}/api/loan/downloadSummary" method="POST">
                <input type="hidden" name="loanId" value="${loanId}">

                <table id="repaymentTable" class="table table-hover align-middle w-100">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 40px;"><input type="checkbox" id="selectAll"></th>
                            <th>Date Paid</th>
                            <th>Loan ID</th>
                            <th>Amount</th>
                            <th>Mode</th>
                            <th>Transaction ID</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${historyList}" var="item">
                            <tr>
                                <td>
                                    <input type="checkbox" name="selectedIds" value="${item.repaymentId}" class="payment-check">
                                </td>
                                <td>${item.actualPaymentDate}</td>
                                <td>${item.loanId}</td>
                                <td class="fw-bold text-success">₹<fmt:formatNumber value="${item.emiAmount}" minFractionDigits="2"/></td>
                                <td><span class="badge border text-dark text-uppercase">${item.paymentMode}</span></td>
                                <td class="text-muted small font-monospace">${item.transactionId}</td>
                                <td><span class="badge bg-success">PAID</span></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div class="d-flex justify-content-between mt-4 border-top pt-3">
                    <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=${viewMode}" class="btn btn-outline-secondary">
                        <i class="bi bi-arrow-left"></i> Back to Loan List
                    </a>
                    <button type="submit" class="btn btn-danger px-5 shadow-sm">
                        <i class="bi bi-file-pdf me-2"></i> Generate PDF Statement
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/dataTables.bootstrap5.min.js"></script>

<script>
$(document).ready(function() {
    // 1. Initialize DataTable
    const table = $('#repaymentTable').DataTable({
        "dom": 'rtip',
        "order": [[1, "desc"]],
        "pageLength": 10,
        "columnDefs": [{ "orderable": false, "targets": 0 }] // Disable sorting on checkbox column
    });

    // 2. Custom Filters logic
    $('#sortOrder').on('change', function() {
        table.order([1, $(this).val()]).draw();
    });

    $('#customSearchInput').on('keyup', function() {
        const colIdx = $('#columnSelector').val();
        if (colIdx === 'all') {
            table.search(this.value).draw();
        } else {
            table.column(colIdx).search(this.value).draw();
        }
    });

    // 3. FIXED: Select All logic (Targets only visible/filtered rows)
    $('#selectAll').on('change', function() {
        const isChecked = this.checked;
        // Select only rows currently visible in the table based on current search
        const rows = table.rows({ 'search': 'applied' }).nodes();
        $('input.payment-check', rows).prop('checked', isChecked);
    });

    // Handle form submission to ensure at least one item is selected
    $('#exportForm').on('submit', function(e) {
        if ($('.payment-check:checked').length === 0) {
            alert('Please select at least one record to export.');
            e.preventDefault();
        }
    });
});
</script>
</body>
</html>