package gr.aueb.cf.gympro.dto;

import java.time.LocalDateTime;

/**
 * Η μορφή κάθε απάντησης σφάλματος του API.
 *
 * @param code      κωδικός σφάλματος για τον client (π.χ. "UserNotFound")
 * @param message   μήνυμα για τον χρήστη
 * @param timestamp πότε συνέβη το σφάλμα
 */
public record ErrorResponseDTO(
        String code,
        String message,
        LocalDateTime timestamp
) {
}