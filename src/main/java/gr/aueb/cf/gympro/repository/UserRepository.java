package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Πρόσβαση στη βάση για τους χρήστες (πίνακας users).
 * Τις βασικές λειτουργίες (save, findById, findAll, delete) τις κληρονομεί από το JpaRepository·
 * εδώ δηλώνουμε μόνο τις επιπλέον αναζητήσεις που χρειαζόμαστε.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Για τη σύνδεση (login): εύρεση χρήστη από το username. */
    Optional<User> findByUsername(String username);

    /** Για την εγγραφή: έλεγχος ότι το username δεν χρησιμοποιείται ήδη. */
    boolean existsByUsername(String username);

    /** Για την εγγραφή: έλεγχος ότι το email δεν χρησιμοποιείται ήδη. */
    boolean existsByEmail(String email);

    /** Π.χ. λίστα όλων των trainers, για να επιλέξει ο admin ποιος κάνει ένα μάθημα. */
    List<User> findAllByRole(Role role);
}