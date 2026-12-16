package gr.aueb.cf.gympro.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Απάντηση σφάλματος όταν τα δεδομένα δεν περνούν τους ελέγχους (@Valid).
 * Περιέχει ένα μήνυμα ανά πεδίο, ώστε ο client να το εμφανίσει δίπλα στο αντίστοιχο πεδίο της φόρμας.
 *
 * @param errors πεδίο → μήνυμα σφάλματος (π.χ. "email" → "Το email δεν έχει έγκυρη μορφή")
 */
public record ValidationErrorResponseDTO(
        String code,
        String message,
        Map<String, String> errors,
        LocalDateTime timestamp
) {
}