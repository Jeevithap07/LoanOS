<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<link rel="stylesheet" href="https://cdn.datatables.net/1.13.6/css/dataTables.bootstrap5.min.css">

<div class="container py-5">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-white py-3">
            <h4 class="mb-0 fw-bold"><i class="bi bi-file-earmark-check me-2 text-success"></i>Select Payments to Export</h4>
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
                    <label class="form-label small fw-bold text-secondary">Filter By</label>
                    <select id="columnSelector" class="form-select">
                        <option value="all">All Columns</option>
                        <option value="1">Date Paid</option>
                        <option value="2">Loan ID</option>
                        <option value="4">Payment Mode</option>
                        <option value="5">Transaction ID</option>
                    </select>
                </div>

                <div class="col-md-6">
                    <label class="form-label small fw-bold text-secondary">Type to Search</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
                        <input type="text" id="customSearchInput" class="form-control" placeholder="Start typing...">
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
                                <td><input type="checkbox" name="selectedIds" value="${item.repaymentId}" class="payment-check"></td>
                                <td>${item.actualPaymentDate}</td>
                                <td>${item.loanId}</td>
                                <td class="fw-bold">Rs. ${item.emiAmount}</td>
                                <td><span class="badge border text-dark">${item.paymentMode}</span></td>
                                <td class="text-muted small">${item.transactionId}</td>
                                <td><span class="badge bg-success">PAID</span></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div class="d-flex justify-content-between mt-4">
                    <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-outline-secondary">Cancel</a>
                    <button type="submit" class="btn btn-success px-5">
                        <i class="bi bi-download me-2"></i> Download Selected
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
    // Initialize DataTable
    const table = $('#repaymentTable').DataTable({
        "dom": 'rtip', // Hides the default search box
        "order": [[1, "desc"]], // Default: Newest to Oldest
        "pageLength": 10,
        "columnDefs": [{ "orderable": false, "targets": 0 }]
    });

    // 1. Sort Order Filter
    $('#sortOrder').on('change', function() {
        const val = $(this).val();
        table.order([1, val]).draw();
    });

    // 2. Custom Search Logic
    $('#customSearchInput').on('keyup', function() {
        const columnIndex = $('#columnSelector').val();
        const searchValue = this.value;

        if (columnIndex === 'all') {
            // Global search
            table.search(searchValue).draw();
        } else {
            // Clear global search and filter specific column
            table.search('').column(columnIndex).search(searchValue).draw();
        }
    });

    // Reset search if the column selector changes
    $('#columnSelector').on('change', function() {
        $('#customSearchInput').val('').trigger('keyup');
    });

    // 3. Select All logic (keeps current filtered view in mind)
    $('#selectAll').on('change', function() {
        const rows = table.rows({ 'search': 'applied' }).nodes();
        $('input[type="checkbox"]', rows).prop('checked', this.checked);
    });
});
</script>