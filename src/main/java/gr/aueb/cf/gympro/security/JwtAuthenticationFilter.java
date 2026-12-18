package gr.aueb.cf.gympro.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Φίλτρο που τρέχει μία φορά σε κάθε HTTP αίτημα, πριν φτάσει στον controller.
 * <p>
 * Αν το αίτημα έχει header "Authorization: Bearer &lt;token&gt;" με έγκυρο token,
 * βάζει τον χρήστη στο SecurityContext (τον «αναγνωρίζει»).
 * Αν δεν έχει token ή το token είναι άκυρο, το αίτημα συνεχίζει ως ανώνυμο.
 * Το αν επιτρέπεται ή όχι η πρόσβαση το αποφασίζει μετά το SecurityConfig.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Διαβάζουμε το header "Authorization"
        String authHeader = request.getHeader("Authorization");

        // 2. Αν δεν υπάρχει ή δεν ξεκινά με "Bearer ", συνεχίζουμε ως ανώνυμος
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Κόβουμε το "Bearer " και κρατάμε μόνο το token
        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // 4. Διαβάζουμε το username (εδώ ελέγχεται υπογραφή και λήξη)
            String username = jwtService.extractUsername(token);

            // 5. Αν δεν έχει ήδη αναγνωριστεί κάποιος σε αυτό το αίτημα
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Φέρνουμε τον χρήστη από τη βάση (υπάρχει ακόμα; άλλαξε ρόλος;)
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(token, userDetails)) {
                    // 7. Δημιουργούμε το «πιστοποιητικό» του χρήστη με τους ρόλους του.
                    //    Ο κωδικός (credentials) είναι null: δεν τον χρειαζόμαστε πια.
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 8. Τον «γράφουμε» ως συνδεδεμένο για αυτό το αίτημα
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (JwtException | UsernameNotFoundException e) {
            // Άκυρο/ληγμένο token ή χρήστης που διαγράφηκε: ΔΕΝ σταματάμε εδώ.
            // Συνεχίζει ως ανώνυμος και το SecurityConfig θα απαντήσει 401 όπου χρειάζεται.
            log.warn("Απορρίφθηκε JWT token: {}", e.getMessage());
        }

        // 9. Δίνουμε το αίτημα στο επόμενο φίλτρο / στον controller
        filterChain.doFilter(request, response);
    }
}