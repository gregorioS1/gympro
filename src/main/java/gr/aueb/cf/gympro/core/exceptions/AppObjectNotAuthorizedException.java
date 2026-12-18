package gr.aueb.cf.gympro.core.exceptions;

/**
 * Ο χρήστης είναι συνδεδεμένος, αλλά δεν έχει δικαίωμα σε αυτό το συγκεκριμένο αντικείμενο
 * (θα αντιστοιχεί σε HTTP 403). Π.χ. ένα μέλος που προσπαθεί να δει τις κρατήσεις άλλου μέλους.
 * <p>
 * new AppObjectNotAuthorizedException("Booking", "...") δίνει κωδικό "BookingNotAuthorized".
 */
public class AppObjectNotAuthorizedException extends AppGenericException {

    private static final String DEFAULT_CODE = "NotAuthorized";

    public AppObjectNotAuthorizedException(String code, String message) {
        super(code + DEFAULT_CODE, message);
    }
}