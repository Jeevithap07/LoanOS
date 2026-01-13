<%@ page isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <title>Error | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
    <div class="container mt-5 text-center">
        <div class="card p-5 shadow">
            <h1 class="text-danger">Something went wrong!</h1>
            <p class="lead">${errorMessage}</p>
            <hr>
            <a href="${pageContext.request.contextPath}/api/loan/dashboard" class="btn btn-primary">Return to Dashboard</a>
        </div>
    </div>
</body>
</html>