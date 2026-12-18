package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.LoginRequestDTO;
import gr.aueb.cf.gympro.dto.LoginResponseDTO;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Υλοποίηση της σύνδεσης: έλεγχος στοιχείων και έκδοση JWT.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements IAuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public LoginResponseDTO login(LoginRequestDTO dto) {
        // 1. Το Spring Security κάνει όλη τη δουλειά:
        //    - φέρνει τον χρήστη μέσω του CustomUserDetailsService (SELECT ... WHERE username = ?)
        //    - συγκρίνει τον κωδικό με το BCrypt hash
        //    Αν κάτι είναι λάθος, πετάει BadCredentialsException (→ 401 στο GlobalExceptionHandler).
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password()));

        // 2. Επιτυχία: ο «principal» είναι ο δικός μας User (γιατί υλοποιεί UserDetails)
        User user = (User) authentication.getPrincipal();

        // 3. Φτιάχνουμε το token
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());

        log.info("Ο χρήστης {} συνδέθηκε ({})", user.getUsername(), user.getRole());
        return new LoginResponseDTO(token, user.getId(), user.getUsername(), user.getRole().name());
    }
}