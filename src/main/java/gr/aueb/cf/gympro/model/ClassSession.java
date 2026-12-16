package gr.aueb.cf.gympro.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Ένα συγκεκριμένο μάθημα στο πρόγραμμα του γυμναστηρίου:
 * ποιο είδος, ποιος trainer, πότε, σε ποια αίθουσα και πόσες θέσεις έχει.
 * Π.χ. "Yoga με τη Μαρία, Δευτέρα 18:00–19:00, Αίθουσα 1, 15 θέσεις".
 */
@Entity
@Table(name = "class_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassSession extends AbstractEntity {

    /** Το είδος του μαθήματος. Στη βάση: στήλη class_type_id (foreign key προς class_types). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_type_id", nullable = false)
    private ClassType classType;

    /**
     * Ο trainer που κάνει το μάθημα. Στη βάση: στήλη trainer_id (foreign key προς users).
     * Ότι ο χρήστης έχει ρόλο TRAINER δεν μπορεί να το ελέγξει η βάση· ελέγχεται στο Service.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainer_id", nullable = false)
    private User trainer;

    /** Ημερομηνία και ώρα έναρξης του μαθήματος. */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /** Ημερομηνία και ώρα λήξης του μαθήματος. */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /** Μέγιστος αριθμός μελών που μπορούν να κλείσουν θέση. */
    @Column(nullable = false)
    private Integer capacity;

    /** Η αίθουσα του μαθήματος (προαιρετικό). */
    @Column(length = 50)
    private String room;
}