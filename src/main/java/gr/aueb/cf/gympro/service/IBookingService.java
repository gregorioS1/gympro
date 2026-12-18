package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.BookingInsertDTO;
import gr.aueb.cf.gympro.dto.BookingReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τις κρατήσεις θέσεων σε μαθήματα.
 */
public interface IBookingService {

    /**
     * Κράτηση θέσης σε μάθημα, με έλεγχο όλων των κανόνων.
     *
     * @param memberId το id του συνδεδεμένου μέλους (από το token)
     */
    BookingReadOnlyDTO bookSession(Long memberId, BookingInsertDTO dto);

    /**
     * Ακύρωση κράτησης (έως 2 ώρες πριν από το μάθημα).
     *
     * @param currentUserId ο συνδεδεμένος χρήστης: μπορεί να ακυρώσει μόνο δικές του κρατήσεις
     */
    BookingReadOnlyDTO cancelBooking(Long id, Long currentUserId);

    /** Ο trainer σημειώνει ότι το μέλος παρακολούθησε το μάθημα. */
    BookingReadOnlyDTO markAttended(Long id);

    /** Το ιστορικό κρατήσεων ενός μέλους. */
    List<BookingReadOnlyDTO> getBookingsByMember(Long memberId);

    /** Οι κρατήσεις ενός μαθήματος (για τον trainer). */
    List<BookingReadOnlyDTO> getBookingsBySession(Long sessionId);
}