package gr.aueb.cf.gympro.security;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotAuthorizedException;
import gr.aueb.cf.gympro.model.User;

/**
 * Έλεγχος «ιδιοκτησίας» δεδομένων.
 * <p>
 * Ένα MEMBER επιτρέπεται να βλέπει μόνο τα δικά του δεδομένα (κρατήσεις, συνδρομές).
 * Οι ADMIN και TRAINER (το «προσωπικό») βλέπουν τα δεδομένα όλων.
 */
public final class OwnershipGuard {

    /** Βοηθητική κλάση με static μεθόδους: δεν φτιάχνουμε αντικείμενά της. */
    private OwnershipGuard() {
    }

    /**
     * Περνάει αν ο χρήστης είναι ο ίδιος ο ιδιοκτήτης ή αν ανήκει στο προσωπικό.
     *
     * @param currentUser ο συνδεδεμένος χρήστης (από το token)
     * @param ownerId     το id του μέλους στο οποίο ανήκουν τα δεδομένα
     * @throws AppObjectNotAuthorizedException (403) αν ένα μέλος ζητά δεδομένα άλλου μέλους
     */
    public static void checkSelfOrStaff(User currentUser, Long ownerId) {
        if (currentUser.getRole() == Role.MEMBER && !currentUser.getId().equals(ownerId)) {
            throw new AppObjectNotAuthorizedException("Access",
                    "Δεν έχετε πρόσβαση στα δεδομένα άλλου μέλους");
        }
    }
}