<%@ include file="header.jsp" %>
<div class="container py-5">
    <div class="card shadow-lg mx-auto" style="max-width: 500px; border-radius: 15px;">
        <div class="card-header bg-dark text-white text-center py-3">
            <%-- Match getApplicationId() --%>
            <h5 class="mb-0">Decision Center: APP-#${loan.applicationId}</h5>
        </div>
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/officer/updateStatus" method="post">
                <%-- Match getApplicationId() --%>
                <input type="hidden" name="id" value="${loan.applicationId}">

                <div class="mb-4 text-center">
                    <%-- Match getLoanAmount() --%>
                    <h3 class="text-success fw-bold">$${loan.loanAmount}</h3>
                    <p class="text-muted">Requested Amount</p>

                    <%-- FIX: Accessing the ID via the customer object with a null check --%>
                    <p class="small text-muted">
                        Customer ID: ${loan.customer != null ? loan.customer.userId : 'Not Assigned'}
                    </p>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">Officer Remarks / Comments</label>
                    <textarea name="remarks" class="form-control" rows="3" required placeholder="Reason for decision..."></textarea>
                </div>

                <div class="d-flex gap-2">
                    <button type="submit" name="action" value="REJECT" class="btn btn-danger w-100 py-2">REJECT</button>
                    <button type="submit" name="action" value="APPROVE" class="btn btn-success w-100 py-2">APPROVE</button>
                </div>
            </form>
        </div>
    </div>
</div>