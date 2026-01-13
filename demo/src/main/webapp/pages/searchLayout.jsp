<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3 class="fw-bold text-dark"><i class="bi bi-search me-2 text-primary"></i>Global Application Search</h3>
        <a href="${pageContext.request.contextPath}/officer/search" class="btn btn-sm btn-outline-secondary">Reset Filters</a>
    </div>

    <div class="card shadow-sm border-0 mb-4 bg-white">
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/officer/search" method="get" class="row g-3">
                <div class="col-md-4">
                    <label class="form-label small fw-bold">APPLICATION ID</label>
                    <input type="text" name="searchTerm" class="form-control" placeholder="Search ID..." value="${searchTerm}">
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-bold">STATUS</label>
                    <select name="status" class="form-select">
                        <option value="ALL">All Statuses</option>
                        <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
                        <option value="APPROVED" ${selectedStatus == 'APPROVED' ? 'selected' : ''}>Approved</option>
                        <option value="REJECTED" ${selectedStatus == 'REJECTED' ? 'selected' : ''}>Rejected</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-bold">MIN AMOUNT</label>
                    <input type="number" name="minAmount" class="form-control" placeholder="0.00" value="${minAmount}">
                </div>
                <div class="col-md-2 d-flex align-items-end">
                    <button type="submit" class="btn btn-primary w-100 fw-bold">SEARCH</button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow border-0">
        <div class="card-body p-0">
            <c:choose>
                <c:when test="${not empty loanList}">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="bg-light small text-uppercase">
                            <tr>
                                <th class="ps-4">Reference</th>
                                <th>Loan Type</th>
                                <th>Amount</th>
                                <th class="text-center">Current Status</th>
                                <th class="text-end pe-4">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${loanList}" var="loan">
                                <tr>
                                    <td class="ps-4">
                                        <%-- Updated from loan.loanId to loan.applicationId --%>
                                        <div class="fw-bold text-primary">APP-#${loan.applicationId}</div>
                                        <div class="text-muted small">Customer: ${loan.customer.username}</div>
                                    </td>
                                    <td>${loan.loanType}</td>
                                    <%-- Updated from loan.approvedAmount to loan.loanAmount --%>
                                    <td class="fw-bold">$${loan.loanAmount}</td>
                                    <td class="text-center">
                                        <span class="badge ${loan.status == 'APPROVED' ? 'bg-success' :
                                                           loan.status == 'REJECTED' ? 'bg-danger' :
                                                           'bg-warning'} px-3">
                                            ${loan.status}
                                        </span>
                                    </td>
                                    <td class="text-end pe-4">
                                        <%-- Updated link to use loan.applicationId --%>
                                        <a href="${pageContext.request.contextPath}/officer/reviewLoan/${loan.applicationId}" class="btn btn-sm btn-outline-dark">View Details</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:when>
                <c:otherwise>
                    <div class="text-center py-5 text-muted">
                        <i class="bi bi-inbox fs-1 opacity-25"></i>
                        <p class="mt-2">No records found. Enter a search term above.</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>