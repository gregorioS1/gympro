package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Η κράτηση θέσης ενός μέλους σε ένα μάθημα.
 * Λειτουργεί ως πίνακας σύνδεσης για τη σχέση πολλά-προς-πολλά μεταξύ μελών και μαθημάτων,
 * με επιπλέον στοιχεία (κατάσταση και ημερομηνία κράτησης).
 * <p>
 * Δεν βάζουμε unique περιορισμό (μέλος, μάθημα) στη βάση, γιατί ένα μέλος μπορεί
 * να ακυρώσει και να ξανακλείσει θέση στο ίδιο μάθημα. Ο κανόνας "μία ενεργή κράτηση
 * ανά μέλος ανά μάθημα" ελέγχεται στο Service.
 */
@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking extends AbstractEntity {

    /** Το μέλος που έκανε την κράτηση. Στη βάση: στήλη member_id (foreign key προς users). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    /** Το μάθημα της κράτησης. Στη βάση: στήλη session_id (foreign key προς class_sessions). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private ClassSession session;

    /** Η κατάσταση της κράτησης· κάθε νέα κράτηση ξεκινά ως BOOKED. */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.BOOKED;

    /**
     * Κανόνας: η ακύρωση επιτρέπεται μόνο για ενεργή κράτηση
     * και μέχρι 2 ώρες πριν ξεκινήσει το μάθημα.
     *
     * @param now η τρέχουσα στιγμή
     * @return true αν η κράτηση μπορεί να ακυρωθεί
     */
    public boolean canBeCancelled(LocalDateTime now) {
        return status == BookingStatus.BOOKED
                && now.isBefore(session.getStartTime().minusHours(2));
    }
}