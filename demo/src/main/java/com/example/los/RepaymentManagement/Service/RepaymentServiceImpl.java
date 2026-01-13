package com.example.los.RepaymentManagement.Service;

import com.example.los.RepaymentManagement.Dao.RepaymentDao;
import com.example.los.ApprovalandDisbursement.Entity.Loan;
import com.example.los.RepaymentManagement.Entity.Repayment;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class RepaymentServiceImpl implements RepaymentService {


    private RepaymentDao repaymentDao;

    public RepaymentServiceImpl(RepaymentDao repaymentDao) {
        this.repaymentDao = repaymentDao;
    }

    @Override
    public List<Repayment> getRepaymentHistory(Integer loanId) {
        return repaymentDao.findByLoanIdAndPaymentStatus(loanId, "PAID");
    }

    @Override
    public List<Repayment> getUpcomingSchedule(Integer loanId) {
        return repaymentDao.findByLoanIdAndPaymentStatus(loanId, "PENDING");
    }

    @Override
    public void deleteRepayment(Integer id) {
        repaymentDao.deleteById(id);
    }

    @Override
    @Transactional
    public void scheduleEMI(Loan loan) {
        BigDecimal total = loan.getApprovedAmount();
        BigDecimal emiAmount = total.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

        for (int i = 1; i <= 12; i++) {
            Repayment repayment = new Repayment();
            repayment.setLoanId(loan.getLoanId());
            repayment.setEmiAmount(emiAmount);
            repayment.setDueDate(LocalDate.now().plusMonths(i));
            repayment.setPaymentStatus("PENDING");
            repaymentDao.save(repayment);
        }
    }

    @Override
    @Transactional
    public void makeRepayment(Integer repaymentId, String mode) {
        Repayment record = repaymentDao.findById(repaymentId).orElseThrow();
        record.setPaymentStatus("PAID");
        record.setActualPaymentDate(LocalDate.now());
        record.setPaymentMode(mode);
        record.setTransactionId("TXN-" + System.currentTimeMillis());
        repaymentDao.save(record);
    }

    @Override
    public void generatePdfSummary(List<Repayment> payments, HttpServletResponse response) throws IOException {
        PdfWriter writer = new PdfWriter(response.getOutputStream());
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        try {
            // Header: Title
            document.add(new Paragraph("OFFICIAL LOAN STATEMENT")
                    .setBold()
                    .setFontSize(18)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Generated on: " + LocalDate.now())
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(10));

            String loanIdDisplay = (payments != null && !payments.isEmpty()) ?
                    payments.get(0).getLoanId().toString() : "N/A";
            document.add(new Paragraph("Loan Account ID: " + loanIdDisplay).setBold());
            document.add(new Paragraph("\n"));

            // Table setup (5 columns)
            float[] columnWidths = {20, 20, 20, 25, 15};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));

            // Adding Styled Headers
            String[] headers = {"Date Paid", "Amount", "Mode", "Transaction ID", "Status"};
            for (String headerTitle : headers) {
                Cell headerCell = new Cell().add(new Paragraph(headerTitle).setBold());
                headerCell.setBackgroundColor(ColorConstants.LIGHT_GRAY); // Set Background
                headerCell.setPadding(5);
                headerCell.setTextAlignment(TextAlignment.LEFT);
                table.addHeaderCell(headerCell);
            }

            // Populate Rows
            for (Repayment p : payments) {
                table.addCell(new Cell().add(new Paragraph(p.getActualPaymentDate() != null ? p.getActualPaymentDate().toString() : "N/A")).setPadding(5));
                table.addCell(new Cell().add(new Paragraph("Rs. " + p.getEmiAmount())).setPadding(5));
                table.addCell(new Cell().add(new Paragraph(p.getPaymentMode() != null ? p.getPaymentMode() : "ONLINE")).setPadding(5));
                table.addCell(new Cell().add(new Paragraph(p.getTransactionId() != null ? p.getTransactionId() : "N/A")).setPadding(5));
                table.addCell(new Cell().add(new Paragraph("PAID")).setPadding(5));
            }

            document.add(table);

            // Footer
            document.add(new Paragraph("\n\nThis is a system-generated document. No signature is required.")
                    .setItalic()
                    .setFontSize(9)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.GRAY));

        } catch (Exception e) {
            throw new IOException("Error generating PDF", e);
        } finally {
            document.close();
        }
    }
    @Override
    @Transactional
    public void generateInitialSchedule(Loan loan) {
        List<Repayment> schedule = new ArrayList<>();
        BigDecimal totalAmount = loan.getApprovedAmount();
        BigDecimal emiAmount = totalAmount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

        for (int i = 1; i <= 12; i++) {
            Repayment repayment = new Repayment();

            // FIX: The database constraint expects the Application ID in the LoanId column
            repayment.setLoanId(loan.getApplicationId());

            // This is for your internal mapping we added earlier
            repayment.setApplicationId(loan.getApplicationId());

            repayment.setEmiAmount(emiAmount);
            repayment.setDueDate(LocalDate.now().plusMonths(i));
            repayment.setPaymentStatus("PENDING");

            schedule.add(repayment);
        }
        repaymentDao.saveAll(schedule);
    }
    @Override
    public List<Repayment> getUpcomingScheduleByAppId(Integer applicationId) {
        // This calls the new DAO method we discussed
        return repaymentDao.findByApplicationIdAndPaymentStatus(applicationId, "PENDING");
    }
    @Override
    public boolean isLoanFullyPaid(Integer applicationId) {
        // FIX: Using the correct method name defined in your DAO
        List<Repayment> pendingEmis = repaymentDao.findByLoanIdAndPaymentStatus(applicationId, "PENDING");
        return (pendingEmis == null || pendingEmis.isEmpty());
    }
}