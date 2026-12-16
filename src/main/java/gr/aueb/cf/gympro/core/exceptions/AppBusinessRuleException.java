package gr.aueb.cf.gympro.core.exceptions;

/**
 * Παραβιάζεται κάποιος επιχειρησιακός κανόνας (θα αντιστοιχεί σε HTTP 409).
 * Π.χ. κράτηση σε γεμάτο μάθημα ή χωρίς ενεργή συνδρομή → κωδικός "BookingRuleViolation".
 */
public class AppBusinessRuleException extends AppGenericException {

    private static final String DEFAULT_CODE = "RuleViolation";

    public AppBusinessRuleException(String code, String message) {
        super(code + DEFAULT_CODE, message);
    }
}