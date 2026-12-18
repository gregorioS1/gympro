package gr.aueb.cf.gympro.core;

import gr.aueb.cf.gympro.core.exceptions.*;
import gr.aueb.cf.gympro.dto.ErrorResponseDTO;
import gr.aueb.cf.gympro.dto.ValidationErrorResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Κεντρικός χειρισμός σφαλμάτων για όλους τους controllers.
 * Κάθε exception μετατρέπεται σε καθαρό JSON με τον σωστό κωδικό HTTP,
 * χωρίς να φαίνονται εσωτερικά στοιχεία της εφαρμογής (stack trace, ονόματα κλάσεων).
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /** 404 Not Found: το αντικείμενο δεν υπάρχει. */
    @ExceptionHandler(AppObjectNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNotFound(AppObjectNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getCode(), e.getMessage());
    }

    /** 409 Conflict: το αντικείμενο υπάρχει ήδη (π.χ. username πιασμένο). */
    @ExceptionHandler(AppObjectAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleAlreadyExists(AppObjectAlreadyExistsException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getCode(), e.getMessage());
    }

    /** 400 Bad Request: μη έγκυρα δεδομένα που ελέγχθηκαν στο Service. */
    @ExceptionHandler(AppObjectInvalidArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidArgument(AppObjectInvalidArgumentException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, e.getCode(), e.getMessage());
    }

    /** 409 Conflict: παραβίαση επιχειρησιακού κανόνα (π.χ. γεμάτο μάθημα). */
    @ExceptionHandler(AppBusinessRuleException.class)
    public ResponseEntity<ErrorResponseDTO> handleBusinessRule(AppBusinessRuleException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getCode(), e.getMessage());
    }

    /** 403 Forbidden: συνδεδεμένος χρήστης χωρίς δικαίωμα σε αυτό το αντικείμενο. */
    @ExceptionHandler(AppObjectNotAuthorizedException.class)
    public ResponseEntity<ErrorResponseDTO> handleNotAuthorized(AppObjectNotAuthorizedException e) {
        return buildResponse(HttpStatus.FORBIDDEN, e.getCode(), e.getMessage());
    }

    /**
     * 400 Bad Request: τα δεδομένα δεν πέρασαν τους ελέγχους του @Valid.
     * Επιστρέφει ένα μήνυμα ανά πεδίο που απέτυχε.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponseDTO> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ValidationErrorResponseDTO body = new ValidationErrorResponseDTO(
                "ValidationError", "Τα δεδομένα δεν είναι έγκυρα", errors, LocalDateTime.now());
        return ResponseEntity.badRequest().body(body);
    }

    /** 400 Bad Request: το JSON που στάλθηκε δεν διαβάζεται (π.χ. λείπει ένα κόμμα). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnreadableBody(HttpMessageNotReadableException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, "MalformedRequest", "Το σώμα του αιτήματος δεν έχει έγκυρη μορφή JSON");
    }

    /** 400 Bad Request: λάθος τύπος στο URL (π.χ. /api/users/abc αντί για αριθμό). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return buildResponse(HttpStatus.BAD_REQUEST, "InvalidParameter",
                "Μη έγκυρη τιμή για την παράμετρο '" + e.getName() + "'");
    }

    /**
     * 401 Unauthorized: λάθος username ή κωδικός στο login.
     * Σκόπιμα ΔΕΝ λέμε ποιο από τα δύο είναι λάθος, ώστε κάποιος κακόβουλος
     * να μη μπορεί να «ψαρέψει» ποια usernames υπάρχουν.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDTO> handleAuthentication(AuthenticationException e) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "InvalidCredentials", "Λάθος username ή κωδικός");
    }

    /** 404 Not Found: η διεύθυνση (URL) δεν υπάρχει. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResource(NoResourceFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, "ResourceNotFound", "Η διεύθυνση δεν υπάρχει");
    }

    /**
     * 500 Internal Server Error: οποιοδήποτε απρόβλεπτο σφάλμα.
     * Η λεπτομέρεια γράφεται στο log (για εμάς), ενώ ο client παίρνει μόνο ένα γενικό μήνυμα.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpected(Exception e) {
        log.error("Απρόβλεπτο σφάλμα", e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "ServerError", "Παρουσιάστηκε απρόβλεπτο σφάλμα");
    }

    /** Βοηθητική μέθοδος που φτιάχνει την απάντηση σφάλματος. */
    private ResponseEntity<ErrorResponseDTO> buildResponse(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorResponseDTO(code, message, LocalDateTime.now()));
    }
}