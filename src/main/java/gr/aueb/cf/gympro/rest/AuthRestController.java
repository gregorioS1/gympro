package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.LoginRequestDTO;
import gr.aueb.cf.gympro.dto.LoginResponseDTO;
import gr.aueb.cf.gympro.dto.UserInsertDTO;
import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;
import gr.aueb.cf.gympro.service.IAuthenticationService;
import gr.aueb.cf.gympro.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Δημόσια endpoints για εγγραφή και σύνδεση χρηστών (δεν απαιτούν token).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Εγγραφή και σύνδεση χρηστών")
public class AuthRestController {

    private final IUserService userService;
    private final IAuthenticationService authenticationService;

    /**
     * Εγγραφή νέου μέλους.
     * Επιστρέφει HTTP 201 Created, με header Location που δείχνει πού βρίσκεται ο νέος χρήστης.
     */
    @Operation(summary = "Εγγραφή νέου μέλους")
    @PostMapping("/register")
    public ResponseEntity<UserReadOnlyDTO> register(@Valid @RequestBody UserInsertDTO dto) {
        UserReadOnlyDTO createdUser = userService.registerMember(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(createdUser.id())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    /**
     * Σύνδεση χρήστη. Επιστρέφει HTTP 200 με το JWT,
     * ή 401 αν το username ή ο κωδικός είναι λάθος.
     */
    @Operation(summary = "Σύνδεση χρήστη (επιστρέφει JWT)")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authenticationService.login(dto));
    }
}