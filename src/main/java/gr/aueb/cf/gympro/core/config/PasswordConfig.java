package gr.aueb.cf.gympro.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Ρυθμίσεις για την κρυπτογράφηση (hashing) των κωδικών.
 */
@Configuration
public class PasswordConfig {

    /**
     * Ο αλγόριθμος hashing κωδικών που θα χρησιμοποιεί όλη η εφαρμογή (BCrypt).
     * Το @Bean λέει στο Spring να δημιουργήσει ένα αντικείμενο PasswordEncoder
     * και να το δίνει σε όποια κλάση το χρειάζεται (π.χ. στο UserService).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}