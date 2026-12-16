package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.Role;
import jakarta.persistence.*;
import lombok.*;

/**
 * Ένα πρόσωπο που χρησιμοποιεί το σύστημα: διαχειριστής, trainer ή μέλος του γυμναστηρίου.
 * Ο {@link Role} καθορίζει τι επιτρέπεται να κάνει ο χρήστης.
 * <p>
 * Αντιστοιχεί στον πίνακα {@code users} (και όχι {@code user}),
 * γιατί το "user" είναι δεσμευμένη λέξη στην PostgreSQL.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor      // απαιτείται από το JPA/Hibernate
@AllArgsConstructor     // απαιτείται από το @Builder
@Builder                // επιτρέπει: User.builder().username("...").build()
public class User extends AbstractEntity {

    /** Μοναδικό όνομα χρήστη για τη σύνδεση. */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Μοναδική διεύθυνση email του χρήστη. */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Ο κωδικός σε μορφή hash (π.χ. με BCrypt).
     * Ο κωδικός σε απλό κείμενο δεν αποθηκεύεται ποτέ στη βάση.
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /**
     * Ο ρόλος του χρήστη.
     * Αποθηκεύεται ως κείμενο ("ADMIN", "TRAINER", "MEMBER") και όχι ως αριθμός,
     * ώστε τα δεδομένα να μένουν σωστά ακόμα κι αν αλλάξει η σειρά των τιμών στο enum.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}