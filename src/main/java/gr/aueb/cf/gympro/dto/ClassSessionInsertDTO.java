package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * Τα δεδομένα για νέο μάθημα στο πρόγραμμα (από τον admin).
 * Η ώρα λήξης ΔΕΝ στέλνεται· υπολογίζεται από τη διάρκεια του είδους μαθήματος.
 */
public record ClassSessionInsertDTO(

        @NotNull(message = "Το είδος μαθήματος είναι υποχρεωτικό")
        Long classTypeId,

        @NotNull(message = "Ο trainer είναι υποχρεωτικός")
        Long trainerId,

        @NotNull(message = "Η ώρα έναρξης είναι υποχρεωτική")
        @Future(message = "Το μάθημα πρέπει να είναι στο μέλλον")
        LocalDateTime startTime,

        @NotNull(message = "Η χωρητικότητα είναι υποχρεωτική")
        @Min(value = 1, message = "Η χωρητικότητα πρέπει να είναι τουλάχιστον 1")
        @Max(value = 100, message = "Η χωρητικότητα μπορεί να είναι έως 100")
        Integer capacity,

        @Size(max = 50, message = "Η αίθουσα μπορεί να έχει έως 50 χαρακτήρες")
        String room
) {
}