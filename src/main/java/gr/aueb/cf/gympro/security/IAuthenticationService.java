package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.LoginRequestDTO;
import gr.aueb.cf.gympro.dto.LoginResponseDTO;

/**
 * Υπηρεσία σύνδεσης χρηστών.
 */
public interface IAuthenticationService {

    /**
     * Ελέγχει username και κωδικό και, αν είναι σωστά, επιστρέφει νέο JWT.
     *
     * @throws org.springframework.security.core.AuthenticationException αν τα στοιχεία είναι λάθος
     */
    LoginResponseDTO login(LoginRequestDTO dto);
}