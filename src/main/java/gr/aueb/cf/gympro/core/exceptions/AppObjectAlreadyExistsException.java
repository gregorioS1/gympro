package gr.aueb.cf.gympro.core.exceptions;

/**
 * Το αντικείμενο υπάρχει ήδη (θα αντιστοιχεί σε HTTP 409).
 * Π.χ. εγγραφή με username που χρησιμοποιείται ήδη → κωδικός "UserAlreadyExists".
 */
public class AppObjectAlreadyExistsException extends AppGenericException {

    private static final String DEFAULT_CODE = "AlreadyExists";

    public AppObjectAlreadyExistsException(String code, String message) {
        super(code + DEFAULT_CODE, message);
    }
}