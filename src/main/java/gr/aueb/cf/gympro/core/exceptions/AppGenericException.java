package gr.aueb.cf.gympro.core.exceptions;

import lombok.Getter;

/**
 * Βασική κλάση για όλα τα σφάλματα της εφαρμογής.
 * Κάθε σφάλμα έχει έναν κωδικό (π.χ. "UserNotFound") για τον client
 * και ένα μήνυμα που εξηγεί τι πήγε στραβά.
 * <p>
 * Κληρονομεί από RuntimeException (unchecked), ώστε:
 * - να μη χρειάζεται δήλωση throws σε κάθε μέθοδο,
 * - το Spring να κάνει αυτόματα rollback της συναλλαγής (transaction) στη βάση.
 */
@Getter
public class AppGenericException extends RuntimeException {

    private final String code;

    public AppGenericException(String code, String message) {
        super(message);
        this.code = code;
    }
}