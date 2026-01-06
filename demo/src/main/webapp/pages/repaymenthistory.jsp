<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Repayment History</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5">
    <h2>Repayment History (Loan ID: ${loanId})</h2>
    <div class="card shadow">
        <table class="table">
            <thead class="table-dark">
                <tr>
                    <th>Payment Date</th>
                    <th>Amount Paid</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${historyList}" var="h">
                    <tr>
                        <td>${h.dueDate}</td>
                        <td>Rs. <fmt:formatNumber value="${h.emiAmount}" /></td>
                        <td><span class="badge bg-success">COMPLETED</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty historyList}">
                    <tr><td colspan="3" class="text-center">No history found.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
    <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-primary mt-3">Back to Dashboard</a>
</div>
</body>
</html>