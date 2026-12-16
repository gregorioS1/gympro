package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Η συνδρομή ενός μέλους σε ένα πακέτο, για συγκεκριμένο χρονικό διάστημα.
 * Ένα μέλος μπορεί να έχει πολλές συνδρομές με τον χρόνο (π.χ. ανανεώσεις),
 * αλλά όχι δύο ενεργές που επικαλύπτονται (ο έλεγχος γίνεται στο Service).
 */
@Entity
@Table(name = "memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membership extends AbstractEntity {

    /** Το μέλος στο οποίο ανήκει η συνδρομή. Στη βάση: στήλη member_id (foreign key προς users). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    /** Το πακέτο της συνδρομής. Στη βάση: στήλη plan_id (foreign key προς membership_plans). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    /** Ημερομηνία έναρξης (χωρίς ώρα, γι' αυτό LocalDate). */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Ημερομηνία λήξης = startDate + plan.durationDays (υπολογίζεται στο Service). */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private MembershipStatus status = MembershipStatus.ACTIVE;

    /**
     * Κανόνας: επιτρέπεται κράτηση μόνο αν η συνδρομή είναι ενεργή
     * και καλύπτει την ημερομηνία του μαθήματος.
     *
     * @param date η ημερομηνία του μαθήματος
     * @return true αν η συνδρομή ισχύει εκείνη την ημερομηνία
     */
    public boolean coversDate(LocalDate date) {
        return status == MembershipStatus.ACTIVE
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }
}