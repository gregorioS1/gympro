package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.MembershipPlanInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipPlanReadOnlyDTO;
import gr.aueb.cf.gympro.service.IMembershipPlanService;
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
 * Endpoints για τα πακέτα συνδρομών.
 * Η ανάγνωση θα επιτρέπεται σε όλους· η δημιουργία, η αλλαγή και η απενεργοποίηση
 * μόνο στον admin (θα ρυθμιστεί με το Spring Security).
 */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Membership Plans", description = "Πακέτα συνδρομών")
public class MembershipPlanRestController {

    private final IMembershipPlanService planService;

    /**
     * Λίστα πακέτων. Με ?activeOnly=true επιστρέφει μόνο όσα διατίθενται για νέες συνδρομές.
     */
    @Operation(summary = "Λίστα πακέτων συνδρομών")
    @GetMapping
    public ResponseEntity<List<MembershipPlanReadOnlyDTO>> getPlans(
            @RequestParam(defaultValue = "false") boolean activeOnly) {

        List<MembershipPlanReadOnlyDTO> plans = activeOnly
                ? planService.getActivePlans()
                : planService.getAllPlans();

        return ResponseEntity.ok(plans);
    }

    @Operation(summary = "Εύρεση πακέτου με id")
    @GetMapping("/{id}")
    public ResponseEntity<MembershipPlanReadOnlyDTO> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    /** Δημιουργία νέου πακέτου. Επιστρέφει 201 Created. */
    @Operation(summary = "Δημιουργία πακέτου (admin)")
    @PostMapping
    public ResponseEntity<MembershipPlanReadOnlyDTO> createPlan(@Valid @RequestBody MembershipPlanInsertDTO dto) {
        MembershipPlanReadOnlyDTO createdPlan = planService.createPlan(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdPlan.id())
                .toUri();

        return ResponseEntity.created(location).body(createdPlan);
    }

    @Operation(summary = "Ενημέρωση πακέτου (admin)")
    @PutMapping("/{id}")
    public ResponseEntity<MembershipPlanReadOnlyDTO> updatePlan(@PathVariable Long id,
                                                                @Valid @RequestBody MembershipPlanInsertDTO dto) {
        return ResponseEntity.ok(planService.updatePlan(id, dto));
    }

    /** Απενεργοποίηση (soft delete): το πακέτο δεν διατίθεται πια για νέες συνδρομές. */
    @Operation(summary = "Απενεργοποίηση πακέτου (admin)")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<MembershipPlanReadOnlyDTO> deactivatePlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.deactivatePlan(id));
    }
}