package gr.aueb.cf.gympro.core.exceptions;

/**
 * Το αντικείμενο που ζητήθηκε δεν υπάρχει (θα αντιστοιχεί σε HTTP 404).
 * Π.χ. new AppObjectNotFoundException("User", "Δεν βρέθηκε χρήστης με id 5")
 * δίνει κωδικό "UserNotFound".
 */
public class AppObjectNotFoundException extends AppGenericException {

    private static final String DEFAULT_CODE = "NotFound";

    public AppObjectNotFoundException(String code, String message) {
        super(code + DEFAULT_CODE, message);
    }
}