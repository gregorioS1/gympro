package gr.aueb.cf.gympro.core.config;

import gr.aueb.cf.gympro.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Η κεντρική ρύθμιση ασφάλειας της εφαρμογής.
 * <ul>
 *   <li>Stateless: ο server δεν κρατά sessions, κάθε αίτημα φέρνει το δικό του JWT</li>
 *   <li>Κανόνες πρόσβασης ανά endpoint και ρόλο</li>
 *   <li>Απαντήσεις 401/403 σε μορφή JSON</li>
 *   <li>CORS για το React frontend</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Από ποιες διευθύνσεις (origins) επιτρέπεται να μας καλεί ο browser.
     * Ορίζεται στο application.properties (app.cors.allowed-origins), ώστε στο deploy
     * να αλλάζει χωρίς αλλαγή κώδικα. Μπορούν να δοθούν πολλές, χωρισμένες με κόμμα.
     */
    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF χρειάζεται μόνο με cookies/sessions. Εμείς στέλνουμε το token σε header.
                .csrf(AbstractHttpConfigurer::disable)

                // CORS: χρησιμοποιεί το corsConfigurationSource() πιο κάτω
                .cors(Customizer.withDefaults())

                // Καμία σελίδα login και κανένα Basic auth: μόνο JWT
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // Stateless: δεν δημιουργείται HTTP session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ===== Κανόνες πρόσβασης (ελέγχονται με τη σειρά, από πάνω προς τα κάτω) =====
                .authorizeHttpRequests(auth -> auth
                        // Δημόσια: εγγραφή, login, Swagger, σελίδα σφαλμάτων
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Δημόσια «βιτρίνα»: πακέτα, είδη μαθημάτων, πρόγραμμα
                        .requestMatchers(HttpMethod.GET, "/api/plans/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/class-types/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/sessions/**").permitAll()

                        // Διαχείριση: μόνο ADMIN
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/plans/**").hasRole("ADMIN")
                        .requestMatchers("/api/class-types/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/sessions/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/memberships/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/memberships/**").hasRole("ADMIN")

                        // Κρατήσεις
                        .requestMatchers(HttpMethod.PATCH, "/api/bookings/*/attend").hasAnyRole("TRAINER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bookings/session/**").hasAnyRole("TRAINER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/bookings/**").hasRole("MEMBER")
                        .requestMatchers(HttpMethod.PATCH, "/api/bookings/*/cancel").hasRole("MEMBER")

                        // Όλα τα υπόλοιπα: αρκεί να είσαι συνδεδεμένος
                        .anyRequest().authenticated()
                )

                // ===== Απαντήσεις σφαλμάτων σε JSON =====
                .exceptionHandling(ex -> ex
                        // 401: δεν ξέρουμε ποιος είσαι (χωρίς token ή άκυρο token)
                        .authenticationEntryPoint((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Unauthorized", "Απαιτείται σύνδεση"))
                        // 403: ξέρουμε ποιος είσαι, αλλά ο ρόλος σου δεν επιτρέπεται εδώ
                        .accessDeniedHandler((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_FORBIDDEN,
                                        "Forbidden", "Δεν έχετε δικαίωμα πρόσβασης"))
                )

                // Το φίλτρο μας τρέχει ΠΡΙΝ από το κλασικό φίλτρο username/password του Spring
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Ο «ελεγκτής» username/password που θα χρησιμοποιήσει το login endpoint.
     * Το Spring τον στήνει αυτόματα από τον CustomUserDetailsService και τον PasswordEncoder (BCrypt).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * CORS: επιτρέπει στο React (Vite dev server, θύρα 5173) να καλεί το API μας.
     * Χωρίς αυτό ο browser θα μπλόκαρε τα αιτήματα από άλλη «προέλευση» (origin).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Γράφει απάντηση σφάλματος σε JSON, στην ίδια μορφή με το ErrorResponseDTO:
     * { "code": ..., "message": ..., "timestamp": ... }
     */
    private void writeError(HttpServletResponse response, int status,
                            String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");   // για να φαίνονται σωστά τα ελληνικά
        response.getWriter().write(
                "{\"code\":\"" + code + "\","
                        + "\"message\":\"" + message + "\","
                        + "\"timestamp\":\"" + LocalDateTime.now() + "\"}");
    }
}