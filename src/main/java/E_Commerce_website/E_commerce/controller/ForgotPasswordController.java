package E_Commerce_website.E_commerce.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import E_Commerce_website.E_commerce.model.PasswordResetToken;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.PasswordResetTokenRepository;
import E_Commerce_website.E_commerce.repository.UserRepository;
import E_Commerce_website.E_commerce.service.BrevoEmailService;
import E_Commerce_website.E_commerce.service.ForgotPasswordService;

@RestController
@RequestMapping("/api/auth")
public class ForgotPasswordController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    @Autowired
    private BrevoEmailService brevoEmailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${app.base-url:http://localhost:8080}")
    private String appBaseUrl;

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> processForgotPassword(@RequestParam("email") String email) {
        Map<String, String> response = new HashMap<>();
        UserDtls user = userRepository.findByEmail(email);

        if (user == null) {
            response.put("status", "error");
            response.put("message", "No account found with this email.");
            return ResponseEntity.ok(response);
        }

        forgotPasswordService.deleteTokenByUser(user);

        String token = java.util.UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        tokenRepository.save(resetToken);

        try {
            String resetLink = appBaseUrl + "/api/auth/reset-password?token=" + token;
            brevoEmailService.sendResetPasswordEmail(user.getEmail(), user.getName(), resetLink);
            response.put("status", "success");
            response.put("message", "Password reset link sent to your email!");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to send email. Please try again later.");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> getResetPasswordForm(@RequestParam("token") String token) {
        Map<String, Object> response = new HashMap<>();
        PasswordResetToken resetToken = tokenRepository.findByToken(token);

        if (resetToken == null || resetToken.isExpired()) {
            response.put("valid", false);
            response.put("error", "Invalid or expired token.");
            return ResponseEntity.ok(response);
        }

        response.put("valid", true);
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> processResetPassword(@RequestParam("token") String token,
                                       @RequestParam("password") String password) {
        Map<String, String> response = new HashMap<>();
        PasswordResetToken resetToken = tokenRepository.findByToken(token);

        if (resetToken == null || resetToken.isExpired()) {
            response.put("status", "error");
            response.put("message", "Invalid or expired token.");
            return ResponseEntity.ok(response);
        }

        UserDtls user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);

        forgotPasswordService.deleteTokenByUser(user);

        response.put("status", "success");
        response.put("message", "Password reset successfully! You can now login.");
        return ResponseEntity.ok(response);
    }
}

