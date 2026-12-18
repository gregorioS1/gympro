package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Τα δεδομένα για νέα κράτηση θέσης σε μάθημα.
 * Όταν προστεθεί το Spring Security, το μέλος θα προκύπτει από τον συνδεδεμένο χρήστη
 * και δεν θα στέλνεται από τον client.
 */
public record BookingInsertDTO(

        @NotNull(message = "Το μέλος είναι υποχρεωτικό")
        Long memberId,

        @NotNull(message = "Το μάθημα είναι υποχρεωτικό")
        Long sessionId
) {
}