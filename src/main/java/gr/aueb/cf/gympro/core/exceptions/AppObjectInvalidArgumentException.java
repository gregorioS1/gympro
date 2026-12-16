package gr.aueb.cf.gympro.core.exceptions;

/**
 * Τα δεδομένα που στάλθηκαν δεν είναι έγκυρα (θα αντιστοιχεί σε HTTP 400).
 * Π.χ. μάθημα με ώρα λήξης πριν από την ώρα έναρξης → κωδικός "ClassSessionInvalidArgument".
 */
public class AppObjectInvalidArgumentException extends AppGenericException {

    private static final String DEFAULT_CODE = "InvalidArgument";

    public AppObjectInvalidArgumentException(String code, String message) {
        super(code + DEFAULT_CODE, message);
    }
}