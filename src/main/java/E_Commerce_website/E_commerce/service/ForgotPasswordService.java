package E_Commerce_website.E_commerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import E_Commerce_website.E_commerce.model.UserDtls;
import E_Commerce_website.E_commerce.repository.PasswordResetTokenRepository;
import E_Commerce_website.E_commerce.repository.UserRepository;

@Service
public class ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;

    public ForgotPasswordService(UserRepository userRepository,
                                 PasswordResetTokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
    }

    // Delete token safely in a transaction
    @Transactional
    public void deleteTokenByUser(UserDtls user) {
        tokenRepository.deleteByUser(user);
    }

    // Optional: delete user by email if you really want (use with caution!)
    @Transactional
    public void deleteUserByEmail(String email) {
        UserDtls user = userRepository.findByEmail(email);
        if (user != null) {
            userRepository.delete(user);
        }
    }
}
