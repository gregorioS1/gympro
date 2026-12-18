package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.MembershipInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipReadOnlyDTO;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.security.OwnershipGuard;
import gr.aueb.cf.gympro.service.IMembershipService;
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
 * Endpoints για τις συνδρομές μελών.
 * Δημιουργία και ακύρωση: μόνο ADMIN (ρυθμίζεται στο SecurityConfig).
 * Προβολή: το ίδιο το μέλος για τις δικές του, ή το προσωπικό για όλες.
 */
@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
@Tag(name = "Memberships", description = "Συνδρομές μελών")
public class MembershipRestController {

    private final IMembershipService membershipService;

    @Operation(summary = "Νέα συνδρομή μέλους (admin)")
    @PostMapping
    public ResponseEntity<MembershipReadOnlyDTO> createMembership(@Valid @RequestBody MembershipInsertDTO dto) {
        MembershipReadOnlyDTO created = membershipService.createMembership(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Οι δικές μου συνδρομές")
    @GetMapping("/me")
    public ResponseEntity<List<MembershipReadOnlyDTO>> getMyMemberships(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(membershipService.getMembershipsByMember(currentUser.getId()));
    }

    @Operation(summary = "Εύρεση συνδρομής με id (το ίδιο το μέλος ή προσωπικό)")
    @GetMapping("/{id}")
    public ResponseEntity<MembershipReadOnlyDTO> getMembershipById(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {

        MembershipReadOnlyDTO membership = membershipService.getMembershipById(id);
        // Ελέγχουμε ΜΕΤΑ τη φόρτωση, γιατί μόνο τότε ξέρουμε σε ποιο μέλος ανήκει
        OwnershipGuard.checkSelfOrStaff(currentUser, membership.memberId());
        return ResponseEntity.ok(membership);
    }

    @Operation(summary = "Ιστορικό συνδρομών μέλους (το ίδιο το μέλος ή προσωπικό)")
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<MembershipReadOnlyDTO>> getMembershipsByMember(
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser,
            @PathVariable Long memberId) {

        OwnershipGuard.checkSelfOrStaff(currentUser, memberId);
        return ResponseEntity.ok(membershipService.getMembershipsByMember(memberId));
    }

    @Operation(summary = "Ακύρωση συνδρομής (admin)")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<MembershipReadOnlyDTO> cancelMembership(@PathVariable Long id) {
        return ResponseEntity.ok(membershipService.cancelMembership(id));
    }
}