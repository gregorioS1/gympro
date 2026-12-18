package gr.aueb.cf.gympro.dto;

import gr.aueb.cf.gympro.core.enums.BookingStatus;

import java.time.LocalDateTime;

/**
 * Τα στοιχεία μιας κράτησης όπως τα επιστρέφει το API,
 * μαζί με τα βασικά στοιχεία του μαθήματος (είδος, trainer, ώρα, αίθουσα).
 */
public record BookingReadOnlyDTO(
        Long id,
        Long memberId,
        String memberFullName,
        Long sessionId,
        String classTypeName,
        String trainerFullName,
        LocalDateTime sessionStartTime,
        String room,
        BookingStatus status,
        LocalDateTime bookedAt
) {
}