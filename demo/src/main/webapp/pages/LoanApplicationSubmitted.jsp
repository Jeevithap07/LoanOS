<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Submission Successful</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .gradient-custom { background: linear-gradient(to right, #ece9e6, #ffffff); min-height: 100vh; }
        .card-custom { border-radius: 1rem; border: none; box-shadow: 0 0.5rem 1rem 0 rgba(0, 0, 0, 0.1); }
        .app-id-box { background-color: #f0f7ff; border: 2px dashed #0d6efd; font-family: 'Courier New', Courier, monospace; font-size: 1.5rem; }
    </style>
</head>
<body class="gradient-custom d-flex align-items-center">

<div class="container">
    <div class="row justify-content-center">
        <div class="col-12 col-md-8 col-lg-6">
            <div class="card card-custom p-4 p-md-5 text-center">
                <div class="mb-4">
                    <i class="fas fa-check-circle text-success fa-4x"></i>
                </div>
                <h1 class="h3 mb-3 fw-bold">Application Successfully Submitted!</h1>
                <p class="text-muted">Thank you for choosing our service. Your details have been recorded.</p>

                <div class="my-4">
                    <span class="text-uppercase small text-secondary fw-bold">Your Application ID</span>
                    <div class="app-id-box p-3 mt-2 text-primary fw-bold" id="applicationId">
                        ${sessionScope.applicationId}
                    </div>
                </div>

                <p class="mb-4">
                    <i class="fas fa-info-circle text-info"></i>
                    ApplicationID can be used for tracking status.
                </p>

                <div class="d-grid gap-2 d-sm-flex justify-content-sm-center">
                    <button type="button" class="btn btn-primary btn-lg px-4" onclick="fetchTrackingUpdate()">
                        Track Status
                    </button>

                    <a href="${pageContext.request.contextPath}/api/loan/viewSchedule?loanId=${sessionScope.applicationId}"
                       class="btn btn-success btn-lg px-4">
                        View EMI Schedule
                    </a>

                    <a href="${pageContext.request.contextPath}/api/loan_application" class="btn btn-outline-secondary btn-lg px-4">New Application</a>
                </div>
                <div id="ajaxResponse" class="mt-4"></div>
            </div>
        </div>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script>
    function fetchTrackingUpdate() {
        const appId = $("#applicationId").text().trim();
        const responseDiv = $("#ajaxResponse");
        responseDiv.html('<div class="spinner-border text-primary" role="status"></div>');

        $.ajax({
            url: "${pageContext.request.contextPath}/api/loan/status",
            type: "GET",
            data: { id: appId },
            success: function(data) {
                responseDiv.html('<div class="alert alert-success mt-2">Status: <strong>Processing</strong></div>');
            },
            error: function() {
                setTimeout(() => {
                    responseDiv.html('<div class="alert alert-warning mt-2 italic">Ajax Connection Live: Application is currently in the queue.</div>');
                }, 1000);
            }
        });
    }
</script>
</body>
</html>