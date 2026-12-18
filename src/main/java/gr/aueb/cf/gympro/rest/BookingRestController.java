package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.BookingInsertDTO;
import gr.aueb.cf.gympro.dto.BookingReadOnlyDTO;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.security.OwnershipGuard;
import gr.aueb.cf.gympro.service.IBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints για τις κρατήσεις θέσεων σε μαθήματα.
 * <p>
 * Ο συνδεδεμένος χρήστης έρχεται από το JWT μέσω του @AuthenticationPrincipal.
 * Το @Parameter(hidden = true) τον κρύβει από το Swagger, γιατί δεν τον στέλνει ο client.
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Κρατήσεις θέσεων σε μαθήματα")
public class BookingRestController {

    private final IBookingService bookingService;

    @Operation(summary = "Κράτηση θέσης σε μάθημα (μέλος)")
    @PostMapping
    public ResponseEntity<BookingReadOnlyDTO> bookSession(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody BookingInsertDTO dto) {

        // Το μέλος είναι ΠΑΝΤΑ ο συνδεδεμένος χρήστης
        BookingReadOnlyDTO created = bookingService.bookSession(currentUser.getId(), dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Ακύρωση δικής μου κράτησης (έως 2 ώρες πριν)")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingReadOnlyDTO> cancelBooking(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id, currentUser.getId()));
    }

    @Operation(summary = "Σημείωση παρουσίας (trainer/admin)")
    @PatchMapping("/{id}/attend")
    public ResponseEntity<BookingReadOnlyDTO> markAttended(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.markAttended(id));
    }

    @Operation(summary = "Οι δικές μου κρατήσεις")
    @GetMapping("/me")
    public ResponseEntity<List<BookingReadOnlyDTO>> getMyBookings(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(bookingService.getBookingsByMember(currentUser.getId()));
    }

    @Operation(summary = "Ιστορικό κρατήσεων μέλους (το ίδιο το μέλος ή προσωπικό)")
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BookingReadOnlyDTO>> getBookingsByMember(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser,
            @PathVariable Long memberId) {

        // Ένα MEMBER βλέπει μόνο το δικό του ιστορικό (αλλιώς 403)
        OwnershipGuard.checkSelfOrStaff(currentUser, memberId);
        return ResponseEntity.ok(bookingService.getBookingsByMember(memberId));
    }

    @Operation(summary = "Κρατήσεις ενός μαθήματος (trainer/admin)")
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<BookingReadOnlyDTO>> getBookingsBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(bookingService.getBookingsBySession(sessionId));
    }
}