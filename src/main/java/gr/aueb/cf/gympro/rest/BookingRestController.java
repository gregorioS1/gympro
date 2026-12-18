package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.BookingInsertDTO;
import gr.aueb.cf.gympro.dto.BookingReadOnlyDTO;
import gr.aueb.cf.gympro.service.IBookingService;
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
 * Endpoints για τις κρατήσεις θέσεων σε μαθήματα.
 * Με το Spring Security: κράτηση/ακύρωση από το μέλος, σημείωση παρουσίας από τον trainer.
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Κρατήσεις θέσεων σε μαθήματα")
public class BookingRestController {

    private final IBookingService bookingService;

    @Operation(summary = "Κράτηση θέσης σε μάθημα (μέλος)")
    @PostMapping
    public ResponseEntity<BookingReadOnlyDTO> bookSession(@Valid @RequestBody BookingInsertDTO dto) {
        BookingReadOnlyDTO created = bookingService.bookSession(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Ακύρωση κράτησης (έως 2 ώρες πριν)")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingReadOnlyDTO> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

    @Operation(summary = "Σημείωση παρουσίας (trainer)")
    @PatchMapping("/{id}/attend")
    public ResponseEntity<BookingReadOnlyDTO> markAttended(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.markAttended(id));
    }

    @Operation(summary = "Ιστορικό κρατήσεων μέλους")
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BookingReadOnlyDTO>> getBookingsByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(bookingService.getBookingsByMember(memberId));
    }

    @Operation(summary = "Κρατήσεις ενός μαθήματος (trainer)")
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<BookingReadOnlyDTO>> getBookingsBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(bookingService.getBookingsBySession(sessionId));
    }
}