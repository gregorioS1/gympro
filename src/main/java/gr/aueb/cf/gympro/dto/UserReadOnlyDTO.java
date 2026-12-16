package gr.aueb.cf.gympro.dto;

import gr.aueb.cf.gympro.core.enums.Role;

import java.time.LocalDateTime;

/**
 * Τα στοιχεία ενός χρήστη όπως τα επιστρέφει το API.
 * Δεν περιέχει ποτέ τον κωδικό (ούτε το hash του).
 */
public record UserReadOnlyDTO(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        Role role,
        LocalDateTime createdAt
) {
}