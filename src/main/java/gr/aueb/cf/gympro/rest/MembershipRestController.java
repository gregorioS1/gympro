package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.MembershipInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipReadOnlyDTO;
import gr.aueb.cf.gympro.service.IMembershipService;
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
 * Endpoints για τις συνδρομές μελών.
 * Τη δημιουργία και την ακύρωση θα τις κάνει μόνο ο admin· το μέλος θα βλέπει μόνο τις δικές του
 * (θα ρυθμιστεί με το Spring Security).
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

    @Operation(summary = "Εύρεση συνδρομής με id")
    @GetMapping("/{id}")
    public ResponseEntity<MembershipReadOnlyDTO> getMembershipById(@PathVariable Long id) {
        return ResponseEntity.ok(membershipService.getMembershipById(id));
    }

    @Operation(summary = "Ιστορικό συνδρομών ενός μέλους")
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<MembershipReadOnlyDTO>> getMembershipsByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(membershipService.getMembershipsByMember(memberId));
    }

    @Operation(summary = "Ακύρωση συνδρομής (admin)")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<MembershipReadOnlyDTO> cancelMembership(@PathVariable Long id) {
        return ResponseEntity.ok(membershipService.cancelMembership(id));
    }
}