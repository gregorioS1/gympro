package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Ένα πρόσωπο που χρησιμοποιεί το σύστημα: διαχειριστής, trainer ή μέλος του γυμναστηρίου.
 * Ο {@link Role} καθορίζει τι επιτρέπεται να κάνει ο χρήστης.
 * <p>
 * Αντιστοιχεί στον πίνακα {@code users} (και όχι {@code user}),
 * γιατί το "user" είναι δεσμευμένη λέξη στην PostgreSQL.
 * <p>
 * Υλοποιεί το {@link UserDetails}, ώστε το Spring Security να μπορεί
 * να τον χρησιμοποιεί απευθείας για authentication και authorization.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor      // απαιτείται από το JPA/Hibernate
@AllArgsConstructor     // απαιτείται από το @Builder
@Builder                // επιτρέπει: User.builder().username("...").build()
public class User extends AbstractEntity implements UserDetails {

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

    // ===================== UserDetails (Spring Security) =====================

    /**
     * Τα δικαιώματα του χρήστη, όπως τα καταλαβαίνει το Spring Security.
     * Κατά σύμβαση έχουν πρόθεμα "ROLE_", π.χ. ROLE_ADMIN, ROLE_TRAINER, ROLE_MEMBER.
     * Έτσι αργότερα μπορούμε να γράφουμε απλώς hasRole("ADMIN").
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Ο κωδικός που θα συγκρίνει το Spring Security κατά το login.
     * Επιστρέφουμε το BCrypt hash: το Spring θα κάνει hash τον κωδικό που πληκτρολογήθηκε
     * και θα συγκρίνει τα δύο hashes (ο αρχικός κωδικός δεν «ξεκλειδώνεται» ποτέ).
     */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    // Το getUsername() το φτιάχνει ήδη το Lombok (@Getter) από το πεδίο username.
    // Οι υπόλοιπες μέθοδοι του UserDetails (isAccountNonExpired, isAccountNonLocked,
    // isCredentialsNonExpired, isEnabled) έχουν default τιμή true, οπότε δεν τις γράφουμε.
}