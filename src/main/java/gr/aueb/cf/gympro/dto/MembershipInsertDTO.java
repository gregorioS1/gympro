package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Τα δεδομένα για νέα συνδρομή μέλους (από τον admin).
 * Η ημερομηνία λήξης ΔΕΝ στέλνεται· υπολογίζεται από τη διάρκεια του πακέτου.
 */
public record MembershipInsertDTO(

        @NotNull(message = "Το μέλος είναι υποχρεωτικό")
        Long memberId,

        @NotNull(message = "Το πακέτο είναι υποχρεωτικό")
        Long planId,

        @NotNull(message = "Η ημερομηνία έναρξης είναι υποχρεωτική")
        @FutureOrPresent(message = "Η ημερομηνία έναρξης δεν μπορεί να είναι στο παρελθόν")
        LocalDate startDate
) {
}