package com.anderson.payment.infrastructure.pdf;

import com.anderson.payment.domain.model.Invoice;
import com.anderson.payment.domain.model.Subscription;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
@Slf4j
public class InvoicePdfGenerator {

    public byte[] generate(Invoice invoice, Subscription subscription) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            Font bold = new Font(Font.HELVETICA, 14, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 12, Font.NORMAL);

            document.add(new Paragraph("Invoice #" + invoice.getId(), bold));
            document.add(new Paragraph("Customer: " + invoice.getCustomerId(), normal));
            document.add(new Paragraph("Subscription ID: " + invoice.getSubscriptionId(), normal));
            document.add(new Paragraph("Description: " + invoice.getDescription(), normal));
            document.add(new Paragraph("Amount: " + invoice.getAmount() + " " + invoice.getCurrency(), bold));
            document.add(new Paragraph("Status: " + invoice.getStatus(), normal));
            document.add(new Paragraph("Due Date: " + invoice.getDueDate(), normal));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF for invoice {}", invoice.getId(), e);
            throw new RuntimeException("PDF generation failed", e);
        }
    }
}
