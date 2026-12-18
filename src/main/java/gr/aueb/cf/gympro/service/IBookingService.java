package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.BookingInsertDTO;
import gr.aueb.cf.gympro.dto.BookingReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τις κρατήσεις θέσεων σε μαθήματα.
 */
public interface IBookingService {

    /** Κράτηση θέσης σε μάθημα, με έλεγχο όλων των κανόνων. */
    BookingReadOnlyDTO bookSession(BookingInsertDTO dto);

    /** Ακύρωση κράτησης (έως 2 ώρες πριν από το μάθημα). */
    BookingReadOnlyDTO cancelBooking(Long id);

    /** Ο trainer σημειώνει ότι το μέλος παρακολούθησε το μάθημα. */
    BookingReadOnlyDTO markAttended(Long id);

    /** Το ιστορικό κρατήσεων ενός μέλους. */
    List<BookingReadOnlyDTO> getBookingsByMember(Long memberId);

    /** Οι κρατήσεις ενός μαθήματος (για τον trainer). */
    List<BookingReadOnlyDTO> getBookingsBySession(Long sessionId);
}