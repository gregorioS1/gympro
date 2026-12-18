package gr.aueb.cf.gympro.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Τα στοιχεία που στέλνει ο χρήστης για να συνδεθεί.
 *
 * @param username το όνομα χρήστη
 * @param password ο κωδικός σε απλό κείμενο (ελέγχεται με BCrypt, δεν αποθηκεύεται πουθενά)
 */
public record LoginRequestDTO(

        @NotBlank(message = "Το username είναι υποχρεωτικό")
        String username,

        @NotBlank(message = "Ο κωδικός είναι υποχρεωτικός")
        String password
) {
}