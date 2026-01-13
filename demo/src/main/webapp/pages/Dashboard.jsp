<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Executive Dashboard | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <style>
        :root {
            --brand-primary: #1a73e8; /* Modern Professional Blue */
            --brand-dark: #202124;
            --brand-gray: #5f6368;
            --bg-canvas: #f1f3f4;
            --card-radius: 12px;
        }

        body {
            background-color: var(--bg-canvas);
            font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
            color: var(--brand-dark);
        }

        .welcome-section {
            background: #ffffff;
            border-radius: var(--card-radius);
            padding: 2.5rem;
            border: 1px solid #e0e0e0;
            position: relative;
            overflow: hidden;
        }

        .welcome-section::before {
            content: "";
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 6px;
            background: var(--brand-primary);
        }

        .module-header {
            font-size: 0.75rem;
            font-weight: 700;
            color: var(--brand-gray);
            text-transform: uppercase;
            letter-spacing: 1.5px;
            margin-bottom: 1.5rem;
        }

        .dashboard-card {
            background: #ffffff;
            border: 1px solid #e0e0e0;
            border-radius: var(--card-radius);
            transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
            height: 100%;
            display: flex;
            flex-direction: column;
        }

        .dashboard-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 24px rgba(0,0,0,0.08);
            border-color: var(--brand-primary);
        }

        .icon-box {
            width: 48px;
            height: 48px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 10px;
            margin-bottom: 1.25rem;
            background-color: rgba(26, 115, 232, 0.08);
            color: var(--brand-primary);
        }

        .card-title {
            font-size: 1.1rem;
            font-weight: 600;
            margin-bottom: 0.5rem;
        }

        .description-text {
            font-size: 0.88rem;
            color: var(--brand-gray);
            line-height: 1.5;
            margin-bottom: 1.5rem;
            flex-grow: 1;
        }

        .btn-portal {
            background-color: #ffffff;
            color: var(--brand-primary);
            border: 1px solid #dadce0;
            border-radius: 8px;
            font-weight: 500;
            font-size: 0.9rem;
            padding: 0.6rem;
            transition: all 0.2s;
        }

        .btn-portal:hover {
            background-color: var(--brand-primary);
            color: #ffffff;
            border-color: var(--brand-primary);
        }

        .role-badge {
            background: rgba(26, 115, 232, 0.1);
            color: var(--brand-primary);
            font-weight: 600;
            border: 1px solid rgba(26, 115, 232, 0.2);
            border-radius: 6px;
            padding: 0.4rem 1rem;
        }
    </style>
</head>
<body>

<div class="container py-5">
    <div class="welcome-section shadow-sm mb-5">
        <div class="row align-items-center">
            <div class="col-md-9">
                <h2 class="fw-bold mb-2">Workspace Dashboard</h2>
                <p class="mb-0 text-secondary">
                    Logged in as <strong>${sessionScope.loggedInUser.userName}</strong>. Access your loan portfolio and management tools below.
                </p>
            </div>
            <div class="col-md-3 text-md-end mt-3 mt-md-0">
                <span class="role-badge">
                    <i class="bi bi-shield-check me-2"></i>${sessionScope.loggedInUser.role}
                </span>
            </div>
        </div>
    </div>

    <h4 class="module-header">Available Modules</h4>

    <div class="row g-4">
        <c:choose>
            <%-- CUSTOMER VIEW --%>
            <c:when test="${sessionScope.loggedInUser.role == 'CUSTOMER'}">
                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-plus-square-fill fs-4"></i></div>
                        <h5 class="card-title">New Application</h5>
                        <p class="description-text">Initiate a formal request for Personal, Home, or Vehicle financing.</p>
                        <a href="${pageContext.request.contextPath}/api/loan_application" class="btn btn-portal w-100">Start Application</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-pencil-square fs-4"></i></div>
                        <h5 class="card-title">Application Correction</h5>
                        <p class="description-text">Review and resubmit details for applications marked for clarification.</p>
                        <a href="${pageContext.request.contextPath}/api/application/edit" class="btn btn-portal w-100">Modify Records</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-activity fs-4"></i></div>
                        <h5 class="card-title">Portfolio Tracking</h5>
                        <p class="description-text">Monitor the verification status and lifecycle of your active requests.</p>
                        <a href="${pageContext.request.contextPath}/api/customer/status" class="btn btn-portal w-100">View Status</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-calendar3 fs-4"></i></div>
                        <h5 class="card-title">Repayment Calendar</h5>
                        <p class="description-text">Consult your upcoming installment timeline and amortization details.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=schedule" class="btn btn-portal w-100">Open Schedule</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-file-earmark-check fs-4"></i></div>
                        <h5 class="card-title">Payment Ledger</h5>
                        <p class="description-text">Audit the full history of successful installments and processed payments.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=history" class="btn btn-portal w-100">View Ledger</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-download fs-4"></i></div>
                        <h5 class="card-title">Account Statements</h5>
                        <p class="description-text">Generate official PDF certificates and loan summary documents.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/myLoans?view=summary" class="btn btn-portal w-100">Download PDF</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-graph-up-arrow fs-4"></i></div>
                        <h5 class="card-title">Credit Insights</h5>
                        <p class="description-text">Analyze your internal creditworthiness and system-generated risk score.</p>
                        <a href="${pageContext.request.contextPath}/officer/credit/my-score" class="btn btn-portal w-100">Check Rating</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-info-circle fs-4"></i></div>
                        <h5 class="card-title">Knowledge Base</h5>
                        <p class="description-text">Resolve inquiries through our support portal and documentation.</p>
                        <a href="${pageContext.request.contextPath}/api/loan/support/help" class="btn btn-portal w-100">Support Center</a>
                    </div>
                </div>
            </c:when>

            <%-- LOAN OFFICER VIEW --%>
            <c:when test="${sessionScope.loggedInUser.role == 'LOAN_OFFICER'}">
                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-clipboard-check fs-4"></i></div>
                        <h5 class="card-title">Credit Report</h5>
                        <p class="description-text">Access external credit scoring tools and risk evaluations.</p>
                        <a href="${pageContext.request.contextPath}/officer/credit/evaluations" class="btn btn-portal w-100">Open Tools</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-check-circle fs-4"></i></div>
                        <h5 class="card-title">Decision Queue</h5>
                        <p class="description-text">Review and process pending loan applications for approval.</p>
                        <a href="${pageContext.request.contextPath}/officer/approveApplication" class="btn btn-portal w-100">Open Queue</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-x-circle fs-4"></i></div>
                        <h5 class="card-title">Rejections</h5>
                        <p class="description-text">View and manage denied loan requests and officer notes.</p>
                        <a href="${pageContext.request.contextPath}/officer/rejections" class="btn btn-portal w-100">Review Denials</a>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-cash-stack fs-4"></i></div>
                        <h5 class="card-title">Disbursements</h5>
                        <p class="description-text">Initiate fund transfers and finalize approved loan contracts.</p>
                        <a href="${pageContext.request.contextPath}/officer/disburseFunds" class="btn btn-portal w-100">Disburse Funds</a>
                    </div>
                </div>
            </c:when>

            <%-- ADMIN VIEW --%>
            <c:when test="${sessionScope.loggedInUser.role == 'ADMIN'}">
                <div class="col-md-4">
                    <div class="card dashboard-card p-4">
                        <div class="icon-box"><i class="bi bi-people-fill fs-4"></i></div>
                        <h5 class="card-title">User Control</h5>
                        <p class="description-text">Manage system access, roles, and administrative permissions.</p>
                        <a href="${pageContext.request.contextPath}/api/admin/users" class="btn btn-portal w-100">Manage Users</a>
                    </div>
                </div>
            </c:when>

            <c:otherwise>
                <div class="col-12"><div class="alert alert-danger">Error: Role Mismatch.</div></div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>