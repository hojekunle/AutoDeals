package com.autodeals.infrastructure.mail;

import com.autodeals.application.dto.ReceiptDto;
import com.autodeals.domain.entity.Order;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOrderConfirmation(Order order, ReceiptDto receipt) {
        sendDepositConfirmation(order, receipt);
    }

    public void sendDepositConfirmation(Order order, ReceiptDto receipt) {
        String to = order.getBuyer().getEmail();
        String subject = "AutoDeals deposit received — " + order.getReceiptNumber();
        String html = """
                <!DOCTYPE html><html><body style="font-family:Arial,sans-serif;color:#1a1a1a">
                <h1 style="color:#0b3d2e">AutoDeals escrow</h1>
                <h2>Deposit confirmed</h2>
                <p>Hi %s,</p>
                <p>We've received your escrow deposit of <strong>£%s</strong>
                plus service charge <strong>£%s</strong> (total charged now: £%s).</p>
                <p>The vehicle is reserved and removed from cars for sale.
                When you meet the seller, pay the remainder of <strong>£%s</strong>
                in the app — we'll then notify both of you so handover can proceed.</p>
                <p>Receipt: <strong>%s</strong></p>
                <p style="color:#666;font-size:12px">See Terms &amp; Conditions for the flat fee schedule.</p>
                </body></html>
                """.formatted(
                escape(order.getBuyer().getFullName()),
                order.getDepositAmount(),
                order.getServiceCharge(),
                order.getAmountDueNow(),
                order.getRemainderAmount(),
                escape(order.getReceiptNumber())
        );
        sendHtml(to, subject, html);
    }

    public void sendHandoverReady(Order order) {
        String to = order.getBuyer().getEmail();
        String subject = "AutoDeals — remainder paid, ready for handover";
        String html = """
                <!DOCTYPE html><html><body style="font-family:Arial,sans-serif;color:#1a1a1a">
                <h1 style="color:#0b3d2e">AutoDeals</h1>
                <h2>Handover ready</h2>
                <p>Hi %s,</p>
                <p>Your remainder payment of <strong>£%s</strong> is confirmed.
                The seller has been notified — you can collect the vehicle.</p>
                <p>Order: %s</p>
                </body></html>
                """.formatted(
                escape(order.getBuyer().getFullName()),
                order.getRemainderAmount(),
                escape(String.valueOf(order.getId()))
        );
        sendHtml(to, subject, html);
    }

    public void sendSellerDepositNotice(String sellerEmail, Order order, String listingTitle) {
        String subject = "AutoDeals — deposit paid on " + listingTitle;
        String html = """
                <!DOCTYPE html><html><body style="font-family:Arial,sans-serif;color:#1a1a1a">
                <h1 style="color:#0b3d2e">AutoDeals</h1>
                <h2>Buyer deposit received</h2>
                <p>A buyer has paid the escrow deposit for <strong>%s</strong>.
                The listing is reserved. Arrange a meetup; the buyer will pay the remainder
                (£%s) in the app before handover.</p>
                </body></html>
                """.formatted(escape(listingTitle), order.getRemainderAmount());
        sendHtml(sellerEmail, subject, html);
    }

    public void sendSellerHandoverNotice(String sellerEmail, Order order, String listingTitle) {
        String subject = "AutoDeals — ready to hand over " + listingTitle;
        String html = """
                <!DOCTYPE html><html><body style="font-family:Arial,sans-serif;color:#1a1a1a">
                <h1 style="color:#0b3d2e">AutoDeals</h1>
                <h2>Handover authorised</h2>
                <p>The buyer has paid the remainder for <strong>%s</strong>.
                You may now hand over the vehicle.</p>
                <p>Buyer: %s</p>
                </body></html>
                """.formatted(escape(listingTitle), escape(order.getBuyer().getEmail()));
        sendHtml(sellerEmail, subject, html);
    }

    public void sendReceipt(String to, ReceiptDto receipt) {
        String subject = "AutoDeals Receipt — " + receipt.getReceiptNumber();
        String html = buildReceiptHtml(receipt, "Your AutoDeals receipt");
        sendHtml(to, subject, html);
    }

    private void sendHtml(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            helper.setFrom("noreply@autodeals.com");
            mailSender.send(message);
            log.info("Email sent to {} subject={}", to, subject);
        } catch (Exception e) {
            log.warn("Failed to send email to {} (mail may be unconfigured): {}", to, e.getMessage());
        }
    }

    private String buildReceiptHtml(ReceiptDto receipt, String heading) {
        StringBuilder rows = new StringBuilder();
        for (ReceiptDto.LineItem item : receipt.getLineItems()) {
            rows.append("<tr>")
                    .append("<td>").append(escape(item.getDescription())).append("</td>")
                    .append("<td>").append(item.getQuantity()).append("</td>")
                    .append("<td>£").append(item.getUnitPrice()).append("</td>")
                    .append("<td>£").append(item.getLineTotal()).append("</td>")
                    .append("</tr>");
        }
        return """
                <!DOCTYPE html>
                <html><body style="font-family:Arial,sans-serif;color:#1a1a1a">
                <h1 style="color:#0b3d2e">AutoDeals</h1>
                <h2>%s</h2>
                <p>Receipt: <strong>%s</strong></p>
                <p>Buyer: %s (%s)</p>
                <table cellpadding="8" cellspacing="0" border="1" style="border-collapse:collapse;width:100%%">
                  <thead><tr><th>Item</th><th>Qty</th><th>Unit</th><th>Total</th></tr></thead>
                  <tbody>%s</tbody>
                </table>
                <p>Subtotal: £%s<br/>Platform fee: £%s<br/>Tax: £%s<br/>
                <strong>Total: £%s</strong></p>
                <p>Shipping: %s</p>
                <p style="color:#666;font-size:12px">Thank you for choosing AutoDeals.</p>
                </body></html>
                """.formatted(
                escape(heading),
                escape(receipt.getReceiptNumber()),
                escape(receipt.getBuyerName()),
                escape(receipt.getBuyerEmail()),
                rows,
                receipt.getSubtotal(),
                receipt.getPlatformFee(),
                receipt.getTaxAmount(),
                receipt.getTotalAmount(),
                escape(receipt.getShippingAddress())
        );
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
