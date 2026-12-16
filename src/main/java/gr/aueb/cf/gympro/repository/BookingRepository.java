package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.core.enums.BookingStatus;
import gr.aueb.cf.gympro.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Πρόσβαση στη βάση για τις κρατήσεις (πίνακας bookings).
 * Όλες οι αναζητήσεις εδώ προκύπτουν από τα ονόματα των μεθόδων (χωρίς JPQL).
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Κανόνας 2: πόσες κρατήσεις με συγκεκριμένη κατάσταση έχει ένα μάθημα.
     * Με status = BOOKED συγκρίνουμε με τη χωρητικότητα για να δούμε αν είναι γεμάτο.
     */
    long countBySessionIdAndStatus(Long sessionId, BookingStatus status);

    /** Κανόνας 3: αν το μέλος έχει ήδη ενεργή κράτηση στο συγκεκριμένο μάθημα. */
    boolean existsByMemberIdAndSessionIdAndStatus(Long memberId, Long sessionId, BookingStatus status);

    /** Το ιστορικό κρατήσεων ενός μέλους, από την πιο πρόσφατη. */
    List<Booking> findAllByMemberIdOrderByCreatedAtDesc(Long memberId);

    /** Όλες οι κρατήσεις ενός μαθήματος (για να δει ο trainer ποιοι έρχονται). */
    List<Booking> findAllBySessionId(Long sessionId);
}