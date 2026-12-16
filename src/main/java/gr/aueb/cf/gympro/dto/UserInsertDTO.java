package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Τα δεδομένα που στέλνει ο client για τη δημιουργία νέου χρήστη (π.χ. εγγραφή μέλους).
 * Ο κωδικός έρχεται σε απλό κείμενο και μετατρέπεται σε hash στο Service.
 * <p>
 * Δεν υπάρχει πεδίο role: τον ρόλο τον αποφασίζει το Service (η δημόσια εγγραφή δίνει πάντα MEMBER),
 * ώστε κανείς να μην μπορεί να δηλώσει μόνος του ότι είναι ADMIN.
 */
public record UserInsertDTO(

        @NotBlank(message = "Το username είναι υποχρεωτικό")
        @Size(min = 3, max = 50, message = "Το username πρέπει να έχει από 3 έως 50 χαρακτήρες")
        String username,

        @NotBlank(message = "Το email είναι υποχρεωτικό")
        @Email(message = "Το email δεν έχει έγκυρη μορφή")
        @Size(max = 100, message = "Το email μπορεί να έχει έως 100 χαρακτήρες")
        String email,

        @NotBlank(message = "Ο κωδικός είναι υποχρεωτικός")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "Ο κωδικός πρέπει να έχει τουλάχιστον 8 χαρακτήρες, με ένα πεζό, ένα κεφαλαίο και ένα ψηφίο"
        )
        String password,

        @NotBlank(message = "Το όνομα είναι υποχρεωτικό")
        @Size(max = 50, message = "Το όνομα μπορεί να έχει έως 50 χαρακτήρες")
        String firstName,

        @NotBlank(message = "Το επώνυμο είναι υποχρεωτικό")
        @Size(max = 50, message = "Το επώνυμο μπορεί να έχει έως 50 χαρακτήρες")
        String lastName
) {
}