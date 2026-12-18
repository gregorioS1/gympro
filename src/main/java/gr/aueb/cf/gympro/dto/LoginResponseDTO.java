package gr.aueb.cf.gympro.dto;

/**
 * Η απάντηση μετά από επιτυχημένη σύνδεση.
 * Το React θα κρατήσει το token και θα το στέλνει σε κάθε αίτημα
 * ως header "Authorization: Bearer &lt;token&gt;".
 *
 * @param token    το JWT
 * @param userId   το id του χρήστη (χρήσιμο στο frontend)
 * @param username το όνομα χρήστη
 * @param role     ο ρόλος (ADMIN / TRAINER / MEMBER), για να ξέρει το React τι μενού να δείξει
 */
public record LoginResponseDTO(
        String token,
        Long userId,
        String username,
        String role
) {
}