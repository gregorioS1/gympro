package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;
import gr.aueb.cf.gympro.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints για τα στοιχεία των χρηστών.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Στοιχεία χρηστών")
public class UserRestController {

    private final IUserService userService;

    /** Επιστρέφει έναν χρήστη από το id του (HTTP 200), ή σφάλμα αν δεν υπάρχει. */
    @Operation(summary = "Εύρεση χρήστη με id")
    @GetMapping("/{id}")
    public ResponseEntity<UserReadOnlyDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
}