<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Help Desk | LoanOS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">

    <style>
        body { background: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .faq-section { display: none; margin-top: 2rem; }
        .resolution-box { display: none; margin-top: 3rem; background: #e9ecef; border-radius: 10px; padding: 20px; }
        .card { border-radius: 15px; }
    </style>
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="card shadow border-0 mx-auto" style="max-width: 800px;">
        <div class="card-body p-4 p-md-5">
            <h2 class="fw-bold mb-4 text-center"><i class="bi bi-headset me-2"></i>How can we help you?</h2>

            <div class="mb-4">
                <label class="form-label fw-bold">Select the type of issue you are facing:</label>
                <select class="form-select form-select-lg" id="issueCategory" onchange="showQuestions()">
                    <option value="" selected disabled>-- Choose a category --</option>
                    <option value="payment">Payment & Transactions</option>
                    <option value="application">Loan Application Status</option>
                    <option value="account">Account & Security</option>
                </select>
            </div>

            <div id="payment-faqs" class="faq-section">
                <h5 class="mb-3 text-primary">Common Payment Issues</h5>
                <div class="accordion" id="accPayment">
                    <div class="accordion-item">
                        <h2 class="accordion-header">
                            <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#p1" onclick="showResolution()">
                                My payment failed but money was deducted.
                            </button>
                        </h2>
                        <div id="p1" class="accordion-collapse collapse" data-bs-parent="#accPayment">
                            <div class="accordion-body">Don't worry. If the money was deducted, it usually reflects in 24-48 hours. If not, the bank will refund it automatically.</div>
                        </div>
                    </div>
                    <div class="accordion-item">
                        <h2 class="accordion-header">
                            <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#p2" onclick="showResolution()">
                                How do I get a payment receipt?
                            </button>
                        </h2>
                        <div id="p2" class="accordion-collapse collapse" data-bs-parent="#accPayment">
                            <div class="accordion-body">You can go to the "Repayment History" section on your dashboard to view and download all past receipts.</div>
                        </div>
                    </div>
                </div>
            </div>

            <div id="application-faqs" class="faq-section">
                <h5 class="mb-3 text-primary">Loan Status Issues</h5>
                <div class="accordion" id="accApp">
                    <div class="accordion-item">
                        <h2 class="accordion-header">
                            <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#a1" onclick="showResolution()">
                                Why is my loan still 'Pending'?
                            </button>
                        </h2>
                        <div id="a1" class="accordion-collapse collapse" data-bs-parent="#accApp">
                            <div class="accordion-body">Standard verification takes 3-5 business days. Our Loan Officer is currently reviewing your documents.</div>
                        </div>
                    </div>
                </div>
            </div>

            <div id="account-faqs" class="faq-section">
                <h5 class="mb-3 text-primary">Account Help</h5>
                <div class="accordion" id="accAccount">
                    <div class="accordion-item">
                        <h2 class="accordion-header">
                            <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#u1" onclick="showResolution()">
                                How do I update my phone number?
                            </button>
                        </h2>
                        <div id="u1" class="accordion-collapse collapse" data-bs-parent="#accAccount">
                            <div class="accordion-body">Go to "My Profile" in the navbar dropdown to edit your contact details.</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="resolution-box text-center" id="resolutionBox">
                <h5 class="text-success"><i class="bi bi-check-circle-fill me-2"></i>Hope the issue is resolved!</h5>
                <p class="text-muted small">Still need help? Contact us at support@loanos.com</p>
                <hr>
                <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-primary px-4">
                    <i class="bi bi-house-door me-2"></i>Go Back to Dashboard
                </a>
            </div>
        </div>
    </div>
</div>

<script>
    function showQuestions() {
        document.querySelectorAll('.faq-section').forEach(section => section.style.display = 'none');
        document.getElementById('resolutionBox').style.display = 'none';

        const selected = document.getElementById('issueCategory').value;
        if(selected) {
            document.getElementById(selected + '-faqs').style.display = 'block';
        }
    }

    function showResolution() {
        document.getElementById('resolutionBox').style.display = 'block';
    }
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>