package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests για τη domain μέθοδο Booking.canBeCancelled() (κανόνας 4: ακύρωση έως 2 ώρες πριν).
 * Επειδή η μέθοδος δέχεται το «τώρα» ως παράμετρο, μπορούμε να ελέγξουμε ακριβείς χρονικές στιγμές.
 */
class BookingTest {

    private Booking booking;

    @BeforeEach
    void setUp() {
        // Μάθημα στις 18:00 → όριο ακύρωσης στις 16:00
        ClassSession session = ClassSession.builder()
                .startTime(LocalDateTime.of(2027, 1, 10, 18, 0))
                .build();
        booking = Booking.builder().session(session).build();   // status = BOOKED (default)
    }

    @Test
    @DisplayName("Ακυρώνεται 3 ώρες πριν")
    void canCancelThreeHoursBefore() {
        assertThat(booking.canBeCancelled(LocalDateTime.of(2027, 1, 10, 15, 0))).isTrue();
    }

    @Test
    @DisplayName("Ακυρώνεται 1 λεπτό πριν από το όριο (15:59)")
    void canCancelOneMinuteBeforeLimit() {
        assertThat(booking.canBeCancelled(LocalDateTime.of(2027, 1, 10, 15, 59))).isTrue();
    }

    @Test
    @DisplayName("ΔΕΝ ακυρώνεται ακριβώς στο όριο των 2 ωρών (16:00)")
    void cannotCancelExactlyAtLimit() {
        assertThat(booking.canBeCancelled(LocalDateTime.of(2027, 1, 10, 16, 0))).isFalse();
    }

    @Test
    @DisplayName("ΔΕΝ ακυρώνεται 1 ώρα πριν")
    void cannotCancelOneHourBefore() {
        assertThat(booking.canBeCancelled(LocalDateTime.of(2027, 1, 10, 17, 0))).isFalse();
    }

    @Test
    @DisplayName("ΔΕΝ ακυρώνεται κράτηση που είναι ήδη ακυρωμένη")
    void cannotCancelAlreadyCancelled() {
        booking.setStatus(BookingStatus.CANCELLED);
        assertThat(booking.canBeCancelled(LocalDateTime.of(2027, 1, 10, 10, 0))).isFalse();
    }
}