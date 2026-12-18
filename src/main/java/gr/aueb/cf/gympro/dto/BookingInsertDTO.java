package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Τα δεδομένα για νέα κράτηση θέσης σε μάθημα.
 * Το μέλος ΔΕΝ στέλνεται από τον client: προκύπτει από τον συνδεδεμένο χρήστη (JWT),
 * ώστε κανείς να μη μπορεί να κλείσει θέση για λογαριασμό άλλου.
 */
public record BookingInsertDTO(

        @NotNull(message = "Το μάθημα είναι υποχρεωτικό")
        Long sessionId
) {
}