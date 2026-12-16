package gr.aueb.cf.gympro.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Βασική κλάση για όλα τα entities της εφαρμογής.
 * Περιέχει τα πεδία που χρειάζεται κάθε πίνακας (πρωτεύον κλειδί και χρονοσημάνσεις),
 * ώστε να γράφονται μία φορά αντί να επαναλαμβάνονται σε κάθε entity.
 * <p>
 * Το {@code @MappedSuperclass} σημαίνει ότι η κλάση δεν γίνεται πίνακας από μόνη της·
 * τα πεδία της γίνονται στήλες στους πίνακες των entities που την κληρονομούν.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class AbstractEntity {

    /** Πρωτεύον κλειδί, παράγεται αυτόματα από τη βάση (auto-increment). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Πότε δημιουργήθηκε η εγγραφή. Συμπληρώνεται αυτόματα από το Hibernate και δεν αλλάζει ποτέ. */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Πότε τροποποιήθηκε τελευταία φορά η εγγραφή. Ενημερώνεται αυτόματα σε κάθε αλλαγή. */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}