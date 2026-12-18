package gr.aueb.cf.gympro.security;

import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Η «γέφυρα» ανάμεσα στο Spring Security και στη βάση μας.
 * <p>
 * Όταν το Spring Security χρειάζεται έναν χρήστη (στο login ή στον έλεγχο του token),
 * καλεί το loadUserByUsername. Εμείς τον φέρνουμε από τον πίνακα users.
 * Αφού ο User υλοποιεί UserDetails, μπορούμε να τον επιστρέψουμε απευθείας.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Αντίστοιχο SQL: SELECT * FROM users WHERE username = ?
     *
     * @throws UsernameNotFoundException αν δεν υπάρχει χρήστης με αυτό το username
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Δεν βρέθηκε χρήστης: " + username));
    }
}