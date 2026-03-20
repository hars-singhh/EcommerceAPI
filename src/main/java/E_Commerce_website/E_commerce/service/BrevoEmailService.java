package E_Commerce_website.E_commerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BrevoEmailService {

    @Value("${brevo.api-key}")
    private String apiKey;

    @Value("${brevo.sender-email}")
    private String senderEmail;

    @Value("${brevo.sender-name}")
    private String senderName;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    // ------------------ Generic method ------------------
    private void sendEmail(String toEmail, String toName, String subject, String htmlContent) {
        try {
            Map<String, Object> body = new HashMap<>();

            Map<String, String> sender = new HashMap<>();
            sender.put("name", senderName);
            sender.put("email", senderEmail);

            // recipient
            Map<String, String> recipient = new HashMap<>();
            recipient.put("email", toEmail);
            if (toName != null && !toName.isBlank()) {
                recipient.put("name", toName);
            }

            body.put("sender", sender);
            body.put("to", List.of(recipient));
            body.put("subject", subject);
            body.put("htmlContent", htmlContent);

            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(BREVO_API_URL, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to send email. Response: " + response.getBody());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------ 1. Reset Password Email ------------------

    public void sendResetPasswordEmail(String recipientEmail, String recipientName, String resetLink) {
        String subject = "Password Reset Request";

        // Expiration time in minutes (match your backend logic)
        int expiryMinutes = 15;

        String htmlContent = "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "<style>"
                + "  body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }"
                + "  .container { max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #eee; border-radius: 8px; }"
                + "  .header { background-color: #007bff; color: white; padding: 10px; text-align: center; border-radius: 6px 6px 0 0; }"
                + "  .btn { display: inline-block; padding: 12px 20px; margin: 20px 0; background-color: #007bff; color: white; text-decoration: none; border-radius: 6px; }"
                + "  .footer { margin-top: 30px; font-size: 0.9em; color: #666; text-align: center; }"
                + "</style>"
                + "</head>"
                + "<body>"
                + "<div class='container'>"
                + "  <div class='header'><h2>Password Reset Request</h2></div>"
                + "  <p>Hi " + recipientName + ",</p>"
                + "  <p>We received a request to reset your password. Click the button below to reset it:</p>"
                + "  <a href='" + resetLink + "' class='btn'>Reset Password</a>"
                + "  <p><b>Note:</b> This link will expire in " + expiryMinutes + " minutes.</p>"
                + "  <p>If you didn't request a password reset, you can safely ignore this email.</p>"
                + "  <p>For any assistance, contact us at <a href='mailto:harssingh414@gmail.com'>harssingh414@gmail.com</a>.</p>"
                + "  <div class='footer'>© " + LocalDate.now().getYear() + " Your Company. All rights reserved.</div>"
                + "</div>"
                + "</body>"
                + "</html>";

        sendEmail(recipientEmail, recipientName, subject, htmlContent);
    }


    // ------------------ 2. Order Status Email ------------------
    public void sendOrderStatusEmail(String recipientEmail, String recipientName, Map<String, String> orderParams) {
    	String subject = "Your Order Confirmation - ID " + orderParams.get("order_id");

    	String htmlContent = "<!DOCTYPE html>"
    	        + "<html>"
    	        + "<head>"
    	        + "<style>"
    	        + "  body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }"
    	        + "  .container { max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #eee; border-radius: 8px; }"
    	        + "  .header { background-color: #007bff; color: white; padding: 10px; text-align: center; border-radius: 6px 6px 0 0; }"
    	        + "  .order-details { width: 100%; border-collapse: collapse; margin-top: 20px; }"
    	        + "  .order-details th, .order-details td { border: 1px solid #ddd; padding: 8px; text-align: left; }"
    	        + "  .order-details th { background-color: #f2f2f2; }"
    	        + "  .footer { margin-top: 30px; font-size: 0.9em; color: #666; text-align: center; }"
    	        + "  a { color: #007bff; text-decoration: none; }"
    	        + "</style>"
    	        + "</head>"
    	        + "<body>"
    	        + "<div class='container'>"
    	        + "  <div class='header'><h2>Order Confirmation</h2></div>"
    	        + "  <p>Hi " + recipientName + ",</p>"
    	        + "  <p>Thank you for choosing us! Your order has been confirmed. Here are your order details:</p>"
    	        + "  <table class='order-details'>"
    	        + "    <tr><th>Order ID</th><td>" + orderParams.get("order_id") + "</td></tr>"
    	        + "    <tr><th>Product</th><td>" + orderParams.get("name") + "</td></tr>"
    	        + "    <tr><th>Units</th><td>" + orderParams.get("units") + "</td></tr>"
    	        + "    <tr><th>Price</th><td>₹" + orderParams.get("price") + "</td></tr>"
    	        + "    <tr><th>Shipping</th><td>₹" + orderParams.get("cost.shipping") + "</td></tr>"
    	        + "    <tr><th>Tax</th><td>₹" + orderParams.get("cost.tax") + "</td></tr>"
    	        + "    <tr><th>Total</th><td>₹" + orderParams.get("cost.total") + "</td></tr>"
    	        + "  </table>"
    	        + "  <p>If you have any questions, feel free to contact us at <a href='mailto:harssingh414@gmail.com'>harssingh414@gmail.com</a> "
    	        + "or call us at +91-XXXXXXXXXX.</p>"
    	        + "  <p>Have a great day!</p>"
    	        + "  <div class='footer'>© " + LocalDate.now().getYear() + " Ecommerce Hars Singh. All rights reserved.</div>"
    	        + "</div>"
    	        + "</body>"
    	        + "</html>";


        sendEmail(recipientEmail, recipientName, subject, htmlContent);
    }

    // ------------------ 3. Generic Email ------------------
    public void sendGenericEmail(String recipientEmail, String recipientName, String subject, String htmlContent) {
        sendEmail(recipientEmail, recipientName, subject, htmlContent);
    }
}
