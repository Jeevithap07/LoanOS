<!DOCTYPE html>
<html>
<head>
    <title>Loan Application Portal</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">

    <style>
        .btn-dashboard {
            position: absolute;
            top: 20px;
            right: 20px;
        }
        body { background: #f4f7f6; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .loan-card { margin-top: 30px; margin-bottom: 30px; border-radius: 12px; border: none; box-shadow: 0 10px 30px rgba(0,0,0,0.1); }
        .header-bg { background: #0d6efd; color: white; border-radius: 12px 12px 0 0; padding: 20px; }
        .readonly-input { background-color: #e9ecef !important; cursor: not-allowed; }

        /* Terms and Conditions Styling */
        .tc-container {
            background: #fff;
            border: 1px solid #dee2e6;
            border-radius: 6px;
            padding: 10px;
            height: 120px;
            overflow-y: scroll;
            font-size: 0.85rem;
            color: #6c757d;
            margin-bottom: 15px;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <div class="card loan-card">
                <div class="header-bg text-center">
                    <h3 class="mb-0">Loan Application</h3>
                </div>
                <div class="card-body p-4">
                    <form id="loanForm">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Customer ID</label>
                            <input type="number" id="customerId" name="customer.userId"
                                   class="form-control readonly-input"
                                   value="${sessionScope.loggedInUser.userId}"
                                   readonly required>
                            <div class="form-text">Applying as: ${sessionScope.loggedInUser.userName}</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Loan Category</label>
                            <select id="loanType" name="loanType" class="form-select" required>
                                <option value="" selected disabled>-- Select Loan Type --</option>
                                <option value="Home">Home Loan</option>
                                <option value="Personal">Personal Loan</option>
                                <option value="Vehicle">Vehicle Loan</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Required Amount</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-currency-rupee"></i></span>
                                <input type="number" id="loanAmount" name="loanAmount" class="form-control" step="0.01" placeholder="Enter amount" required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Application Date</label>
                            <input type="date" id="applicationDate" name="applicationDate" class="form-control" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Terms & Conditions</label>
                            <div class="tc-container">
                                <h6>1. Eligibility</h6>
                                <p>The applicant must be a resident of India and above 18 years of age.</p>
                                <h6>2. Interest Rates</h6>
                                <p>Rates are subject to market conditions and credit score evaluation.</p>
                                <h6>3. Verification</h6>
                                <p>By applying, you authorize the bank to verify your credit history and documents.</p>
                                <h6>4. Repayment</h6>
                                <p>Late payments may incur penalties and affect your credit score.</p>
                            </div>
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" id="tcCheckbox">
                                <label class="form-check-label" for="tcCheckbox">
                                    I agree to the terms and conditions mentioned above.
                                </label>
                            </div>
                        </div>

                        <button type="submit" id="submitBtn" class="btn btn-primary w-100 py-2 fw-bold" disabled>Apply Now</button>
                    </form>
                    <div id="msg" class="mt-3"></div>
                </div>
            </div>
        </div>
    </div>
    <div class="mt-3 text-center">
        <a href="${pageContext.request.contextPath}/api/dashboard" class="btn btn-secondary">
            <i class="bi bi-house-door"></i> Back to Dashboard
        </a>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script>
$(document).ready(function() {
    // Set default date to today
    $('#applicationDate').val(new Date().toISOString().split('T')[0]);

    // Handle Checkbox Logic to enable/disable button
    $('#tcCheckbox').on('change', function() {
        if($(this).is(':checked')) {
            $('#submitBtn').prop('disabled', false);
        } else {
            $('#submitBtn').prop('disabled', true);
        }
    });

    $('#loanForm').on('submit', function(e) {
        e.preventDefault();

        // Basic validation for the dropdown
        if($('#loanType').val() === "") {
            alert("Please select a loan type.");
            return;
        }

        const formData = $(this).serialize();
        $("#submitBtn").prop("disabled", true).text("Processing...");

        $.ajax({
            url: '${pageContext.request.contextPath}/api/loan/apply',
            type: 'POST',
            data: formData,
            success: function(response) {
                document.open();
                document.write(response);
                document.close();
            },
            error: function() {
                $('#msg').html('<div class="alert alert-danger">System Error: Check DB Connection or Session Status</div>');
                $("#submitBtn").prop("disabled", false).text("Apply Now");
            }
        });
    });
});
</script>
</body>
</html>