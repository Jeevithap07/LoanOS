<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<!DOCTYPE html>
<html>
<head>
    <title>My Applications | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        .option-card { transition: transform 0.2s; border: none; border-radius: 15px; }
        .option-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1) !important; }
        .icon-circle { width: 60px; height: 60px; display: flex; align-items: center; justify-content: center; border-radius: 50%; margin: 0 auto 1rem; }
        .bottom-nav { margin-top: 3rem; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="text-center mb-5">
        <h2 class="fw-bold">My Applications</h2>
        <p class="text-muted">Select how you would like to retrieve your loan records.</p>
    </div>

    <div class="row g-4 justify-content-center">
        <div class="col-md-5">
            <div class="card option-card shadow-sm h-100 text-center p-4">
                <div class="card-body">
                    <div class="icon-circle bg-primary-subtle text-primary">
                        <i class="bi bi-collection-fill fs-3"></i>
                    </div>
                    <h4 class="fw-bold">View All</h4>
                    <p class="text-muted mb-4">Retrieve a complete list of every loan application you have submitted to date.</p>
                    <a href="${pageContext.request.contextPath}/api/applications/list" class="btn btn-primary btn-lg w-100 fw-bold">
                        Get All Applications
                    </a>
                </div>
            </div>
        </div>

        <div class="col-md-5">
            <div class="card option-card shadow-sm h-100 p-4 border-top border-info border-5">
                <div class="card-body">
                    <div class="text-center">
                        <div class="icon-circle bg-info-subtle text-info">
                            <i class="bi bi-search-heart fs-3"></i>
                        </div>
                        <h4 class="fw-bold">Find Specific</h4>
                        <p class="text-muted">Enter a specific Application ID to view its detailed status and history.</p>
                    </div>

                    <div class="mt-3">
                        <div class="input-group mb-3">
                            <span class="input-group-text bg-white"><i class="bi bi-hash"></i></span>
                            <input type="number" id="searchId" class="form-control form-control-lg" placeholder="Enter Application ID">
                        </div>
                        <button onclick="searchById()" class="btn btn-info text-white btn-lg w-100 fw-bold">
                            Get By ID
                        </button>
                    </div>
                </div>
            </div>
        </div>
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

<script>
    function searchById() {
        const id = document.getElementById('searchId').value;
        const contextPath = "${pageContext.request.contextPath}";
        if (id) {
            window.location.href = contextPath + "/api/application/details?id=" + id;
        } else {
            alert("Please enter a valid Application ID.");
        }
    }
</script>
</body>
</html>