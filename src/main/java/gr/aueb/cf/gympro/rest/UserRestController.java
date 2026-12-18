package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.dto.UserInsertDTO;
import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;
import gr.aueb.cf.gympro.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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

    /** Λίστα χρηστών με συγκεκριμένο ρόλο, π.χ. /api/users?role=TRAINER */
    @Operation(summary = "Λίστα χρηστών ανά ρόλο")
    @GetMapping
    public ResponseEntity<List<UserReadOnlyDTO>> getUsersByRole(@RequestParam Role role) {
        return ResponseEntity.ok(userService.getUsersByRole(role));
    }

    /** Δημιουργία λογαριασμού trainer. Ο ρόλος TRAINER ορίζεται από το Service, όχι από τον client. */
    @Operation(summary = "Δημιουργία λογαριασμού trainer (admin)")
    @PostMapping("/trainers")
    public ResponseEntity<UserReadOnlyDTO> createTrainer(@Valid @RequestBody UserInsertDTO dto) {
        UserReadOnlyDTO createdTrainer = userService.createTrainer(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(createdTrainer.id())
                .toUri();

        return ResponseEntity.created(location).body(createdTrainer);
    }
}