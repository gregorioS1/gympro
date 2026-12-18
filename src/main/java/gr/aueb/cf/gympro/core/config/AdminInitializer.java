package gr.aueb.cf.gympro.core.config;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Λύνει το πρόβλημα «κότα ή αυγό»: μόνο ένας ADMIN μπορεί να φτιάξει άλλους λογαριασμούς,
 * άρα σε μια καινούργια βάση πρέπει να υπάρχει ένας πρώτος ADMIN.
 * <p>
 * Τρέχει μία φορά σε κάθε εκκίνηση (CommandLineRunner). Αν δεν υπάρχει κανένας ADMIN
 * και έχει οριστεί η μεταβλητή περιβάλλοντος ADMIN_PASSWORD, τον δημιουργεί.
 * Αν υπάρχει ήδη ADMIN, δεν κάνει τίποτα.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.email}")
    private String adminEmail;

    /** Ο κωδικός έρχεται ΜΟΝΟ από μεταβλητή περιβάλλοντος, ποτέ από τον κώδικα. */
    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Υπάρχει ήδη διαχειριστής; Τότε δεν χρειάζεται τίποτα.
        if (!userRepository.findAllByRole(Role.ADMIN).isEmpty()) {
            return;
        }

        // 2. Δεν δόθηκε κωδικός: δεν φτιάχνουμε admin με «εύκολο» κωδικό, απλώς ενημερώνουμε.
        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("Δεν υπάρχει χρήστης ADMIN. Ορίστε τη μεταβλητή ADMIN_PASSWORD "
                    + "για να δημιουργηθεί αυτόματα στην επόμενη εκκίνηση.");
            return;
        }

        // 3. Το username χρησιμοποιείται ήδη από άλλον χρήστη
        if (userRepository.existsByUsername(adminUsername)) {
            log.warn("Το username '{}' υπάρχει ήδη, οπότε δεν δημιουργήθηκε ADMIN.", adminUsername);
            return;
        }

        User admin = User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))   // BCrypt, όπως όλοι οι χρήστες
                .firstName("Διαχειριστής")
                .lastName("GymPro")
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
        log.info("Δημιουργήθηκε ο αρχικός διαχειριστής '{}'.", adminUsername);
    }
}
