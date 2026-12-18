package gr.aueb.cf.gympro.model;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests για τη domain μέθοδο Membership.coversDate() (κανόνας 6).
 * Δεν χρειάζονται mocks: το entity δεν έχει εξαρτήσεις (πλεονέκτημα του DDD).
 * Ελέγχουμε κυρίως τα ΟΡΙΑ, εκεί που συνήθως κρύβονται τα λάθη (off-by-one).
 */
class MembershipTest {

    private Membership membership;

    @BeforeEach
    void setUp() {
        // Συνδρομή από 1/1 έως 30/1/2027
        membership = Membership.builder()
                .startDate(LocalDate.of(2027, 1, 1))
                .endDate(LocalDate.of(2027, 1, 30))
                .build();
    }

    @Test
    @DisplayName("Καλύπτει την πρώτη μέρα (όριο, inclusive)")
    void coversStartDate() {
        assertThat(membership.coversDate(LocalDate.of(2027, 1, 1))).isTrue();
    }

    @Test
    @DisplayName("Καλύπτει την τελευταία μέρα (όριο, inclusive)")
    void coversEndDate() {
        assertThat(membership.coversDate(LocalDate.of(2027, 1, 30))).isTrue();
    }

    @Test
    @DisplayName("Καλύπτει μια μέρα στη μέση")
    void coversMiddleDate() {
        assertThat(membership.coversDate(LocalDate.of(2027, 1, 15))).isTrue();
    }

    @Test
    @DisplayName("Δεν καλύπτει την προηγούμενη μέρα από την έναρξη")
    void doesNotCoverDayBefore() {
        assertThat(membership.coversDate(LocalDate.of(2026, 12, 31))).isFalse();
    }

    @Test
    @DisplayName("Δεν καλύπτει την επόμενη μέρα από τη λήξη")
    void doesNotCoverDayAfter() {
        assertThat(membership.coversDate(LocalDate.of(2027, 1, 31))).isFalse();
    }

    @Test
    @DisplayName("Ακυρωμένη συνδρομή δεν καλύπτει τίποτα")
    void cancelledCoversNothing() {
        membership.setStatus(MembershipStatus.CANCELLED);
        assertThat(membership.coversDate(LocalDate.of(2027, 1, 15))).isFalse();
    }
}