package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.ClassTypeInsertDTO;
import gr.aueb.cf.gympro.dto.ClassTypeReadOnlyDTO;
import gr.aueb.cf.gympro.service.IClassTypeService;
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
 * Endpoints για τα είδη μαθημάτων (π.χ. Yoga, Spinning).
 * Η ανάγνωση θα επιτρέπεται σε όλους· οι αλλαγές μόνο στον admin (με το Spring Security).
 */
@RestController
@RequestMapping("/api/class-types")
@RequiredArgsConstructor
@Tag(name = "Class Types", description = "Είδη μαθημάτων")
public class ClassTypeRestController {

    private final IClassTypeService classTypeService;

    @Operation(summary = "Λίστα ειδών μαθημάτων")
    @GetMapping
    public ResponseEntity<List<ClassTypeReadOnlyDTO>> getAllClassTypes() {
        return ResponseEntity.ok(classTypeService.getAllClassTypes());
    }

    @Operation(summary = "Εύρεση είδους μαθήματος με id")
    @GetMapping("/{id}")
    public ResponseEntity<ClassTypeReadOnlyDTO> getClassTypeById(@PathVariable Long id) {
        return ResponseEntity.ok(classTypeService.getClassTypeById(id));
    }

    @Operation(summary = "Δημιουργία είδους μαθήματος (admin)")
    @PostMapping
    public ResponseEntity<ClassTypeReadOnlyDTO> createClassType(@Valid @RequestBody ClassTypeInsertDTO dto) {
        ClassTypeReadOnlyDTO created = classTypeService.createClassType(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Ενημέρωση είδους μαθήματος (admin)")
    @PutMapping("/{id}")
    public ResponseEntity<ClassTypeReadOnlyDTO> updateClassType(@PathVariable Long id,
                                                                @Valid @RequestBody ClassTypeInsertDTO dto) {
        return ResponseEntity.ok(classTypeService.updateClassType(id, dto));
    }

    /** Διαγραφή. Επιστρέφει 204 No Content (επιτυχία χωρίς σώμα απάντησης). */
    @Operation(summary = "Διαγραφή είδους μαθήματος (admin)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClassType(@PathVariable Long id) {
        classTypeService.deleteClassType(id);
        return ResponseEntity.noContent().build();
    }
}