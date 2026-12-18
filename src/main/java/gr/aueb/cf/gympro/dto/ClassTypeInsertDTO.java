package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.*;

/**
 * Τα δεδομένα για δημιουργία ή ενημέρωση είδους μαθήματος (μόνο από τον admin).
 */
public record ClassTypeInsertDTO(

        @NotBlank(message = "Το όνομα είναι υποχρεωτικό")
        @Size(max = 50, message = "Το όνομα μπορεί να έχει έως 50 χαρακτήρες")
        String name,

        @Size(max = 255, message = "Η περιγραφή μπορεί να έχει έως 255 χαρακτήρες")
        String description,

        @NotNull(message = "Η διάρκεια είναι υποχρεωτική")
        @Positive(message = "Η διάρκεια πρέπει να είναι θετικός αριθμός λεπτών")
        @Max(value = 300, message = "Η διάρκεια μπορεί να είναι έως 300 λεπτά")
        Integer durationMinutes
) {
}