package gr.aueb.cf.gympro.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Δημιουργεί και ελέγχει JSON Web Tokens (JWT).
 * <p>
 * Ένα token έχει 3 μέρη: header.payload.signature
 * <ul>
 *   <li>payload: ποιος είναι ο χρήστης (subject = username), ο ρόλος του και πότε λήγει</li>
 *   <li>signature: υπογραφή με το μυστικό κλειδί, ώστε να μη μπορεί να αλλοιωθεί</li>
 * </ul>
 * Το payload ΔΕΝ είναι κρυπτογραφημένο, οπότε δεν βάζουμε ποτέ μέσα ευαίσθητα δεδομένα.
 */
@Service
public class JwtService {

    /** Το κλειδί υπογραφής (HMAC-SHA), φτιαγμένο από το JWT_SECRET. */
    private final SecretKey signingKey;

    /** Πόσο ζει ένα token, σε milliseconds. */
    private final long expirationMs;

    /**
     * Οι τιμές έρχονται από το application.properties μέσω του @Value.
     * Το secret είναι Base64, οπότε πρώτα το μετατρέπουμε σε bytes και μετά σε κλειδί.
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    /**
     * Φτιάχνει νέο token για τον χρήστη (καλείται μετά από επιτυχημένο login).
     *
     * @param username ο χρήστης (μπαίνει ως "subject" στο token)
     * @param role     ο ρόλος του (ADMIN / TRAINER / MEMBER), για να τον διαβάζει και το React
     * @return το υπογεγραμμένο token ως κείμενο
     */
    public String generateToken(String username, String role) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)          // ποιος είναι
                .claim("role", role)        // επιπλέον πληροφορία (custom claim)
                .issuedAt(now)              // πότε εκδόθηκε
                .expiration(expiresAt)      // πότε λήγει
                .signWith(signingKey)       // υπογραφή με το μυστικό κλειδί
                .compact();                 // σε μορφή κειμένου: xxx.yyy.zzz
    }

    /**
     * Διαβάζει το username από το token.
     * Αν το token είναι αλλοιωμένο ή έχει λήξει, πετάει JwtException.
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Ελέγχει ότι το token ανήκει στον συγκεκριμένο χρήστη.
     * Η υπογραφή και η λήξη ελέγχονται ήδη μέσα στο parseClaims.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername());
    }

    /**
     * Επαληθεύει την υπογραφή και επιστρέφει το περιεχόμενο (claims) του token.
     * Πετάει εξαίρεση αν η υπογραφή δεν ταιριάζει ή αν το token έχει λήξει.
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)     // με ποιο κλειδί ελέγχουμε την υπογραφή
                .build()
                .parseSignedClaims(token)   // έλεγχος υπογραφής + λήξης
                .getPayload();
    }
}