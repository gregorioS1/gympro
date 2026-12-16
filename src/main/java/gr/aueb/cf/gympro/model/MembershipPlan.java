package gr.aueb.cf.gympro.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Πακέτο συνδρομής που προσφέρει το γυμναστήριο (π.χ. Μηνιαία, Τρίμηνη, Ετήσια).
 * Από το πακέτο προκύπτει η διάρκεια και η τιμή κάθε συνδρομής μέλους.
 */
@Entity
@Table(name = "membership_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembershipPlan extends AbstractEntity {

    /** Μοναδικό όνομα του πακέτου, π.χ. "Μηνιαία". */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    private String description;

    /** Διάρκεια σε ημέρες. Από αυτή υπολογίζεται η ημερομηνία λήξης της συνδρομής. */
    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    /**
     * Τιμή του πακέτου.
     * Χρησιμοποιούμε BigDecimal και όχι double, γιατί το double δεν αποθηκεύει
     * ακριβώς τα δεκαδικά και δημιουργεί λάθη στρογγυλοποίησης στα χρήματα.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Αν το πακέτο διατίθεται ακόμα για νέες συνδρομές.
     * Δεν διαγράφουμε παλιά πακέτα, γιατί μπορεί να τα χρησιμοποιούν υπάρχουσες συνδρομές·
     * απλώς τα απενεργοποιούμε.
     */
    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}