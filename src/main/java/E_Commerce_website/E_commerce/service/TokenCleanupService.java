package E_Commerce_website.E_commerce.service;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import E_Commerce_website.E_commerce.repository.PasswordResetTokenRepository;

@Service
public class TokenCleanupService {

    private final PasswordResetTokenRepository tokenRepository;

    public TokenCleanupService(PasswordResetTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // ✅ Runs every 1 hour
    @Scheduled(cron = "0 0 * * * *")
    public void cleanExpiredTokens() {
        tokenRepository.deleteAllExpiredSince(LocalDateTime.now());
        System.out.println("Expired tokens cleaned at: " + LocalDateTime.now());
    }
}

