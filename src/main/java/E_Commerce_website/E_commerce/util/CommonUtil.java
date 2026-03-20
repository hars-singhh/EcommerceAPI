package E_Commerce_website.E_commerce.util;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import E_Commerce_website.E_commerce.model.ProductOrder;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.service.BrevoEmailService;
import E_Commerce_website.E_commerce.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public class CommonUtil {

    @Autowired
    private BrevoEmailService brevoEmailService;

    @Autowired
    private UserService userService;

    // ------------------ Password Reset Email ------------------
    public Boolean sendMail(String url, String recipientEmail, String recipientName) {
        try {
            // ✅ Directly call BrevoEmailService reset method
            brevoEmailService.sendResetPasswordEmail(
                    recipientEmail,
                    recipientName,
                    url
            );
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ------------------ Generate Base URL ------------------
    public static String generateUrl(HttpServletRequest request) {
        String siteUrl = request.getRequestURL().toString();
        return siteUrl.replace(request.getServletPath(), "");
    }

    // ------------------ Product Order Email ------------------
    public Boolean sendMailForProductOrder(ProductOrder order, String status) {
        try {
            Map<String, String> params = new HashMap<>();

            params.put("email", order.getOrderAddress().getEmail());
            params.put("order_id", order.getOrderId());

            // Recipient full name
            String recipientName = order.getOrderAddress().getFirstName() + " " + order.getOrderAddress().getLastName();

            // Product details
            params.put("name", order.getProduct().getTitle());
            params.put("units", order.getQuantity().toString());
            params.put("price", order.getPrice().toString());

            // Derived costs
            double shipping = 50.0;
            double tax = order.getPrice() * order.getQuantity() * 0.18;
            double total = (order.getPrice() * order.getQuantity()) + shipping + tax;

            params.put("cost.shipping", String.valueOf(shipping));
            params.put("cost.tax", String.valueOf(tax));
            params.put("cost.total", String.valueOf(total));

            // ✅ Use Brevo service with name + email
            brevoEmailService.sendOrderStatusEmail(
                    order.getOrderAddress().getEmail(),
                    recipientName,
                    params
            );

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ------------------ Logged-In User ------------------
    public UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        return userService.getUserByEmail(email);
    }
}
