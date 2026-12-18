package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Τα δεδομένα για δημιουργία ή ενημέρωση πακέτου συνδρομής (μόνο από τον admin).
 */
public record MembershipPlanInsertDTO(

        @NotBlank(message = "Το όνομα του πακέτου είναι υποχρεωτικό")
        @Size(max = 50, message = "Το όνομα μπορεί να έχει έως 50 χαρακτήρες")
        String name,

        @Size(max = 255, message = "Η περιγραφή μπορεί να έχει έως 255 χαρακτήρες")
        String description,

        @NotNull(message = "Η διάρκεια είναι υποχρεωτική")
        @Positive(message = "Η διάρκεια πρέπει να είναι θετικός αριθμός ημερών")
        Integer durationDays,

        @NotNull(message = "Η τιμή είναι υποχρεωτική")
        @DecimalMin(value = "0.00", message = "Η τιμή δεν μπορεί να είναι αρνητική")
        @Digits(integer = 8, fraction = 2, message = "Η τιμή μπορεί να έχει έως 2 δεκαδικά ψηφία")
        BigDecimal price
) {
}