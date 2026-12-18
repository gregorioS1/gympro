package gr.aueb.cf.gympro.rest;

import gr.aueb.cf.gympro.dto.ClassSessionInsertDTO;
import gr.aueb.cf.gympro.dto.ClassSessionReadOnlyDTO;
import gr.aueb.cf.gympro.service.IClassSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Endpoints για το πρόγραμμα μαθημάτων.
 * Το πρόγραμμα θα το βλέπουν όλοι· τη δημιουργία μαθημάτων μόνο ο admin (με το Spring Security).
 */
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Class Sessions", description = "Πρόγραμμα μαθημάτων")
public class ClassSessionRestController {

    private final IClassSessionService sessionService;

    @Operation(summary = "Νέο μάθημα στο πρόγραμμα (admin)")
    @PostMapping
    public ResponseEntity<ClassSessionReadOnlyDTO> createSession(@Valid @RequestBody ClassSessionInsertDTO dto) {
        ClassSessionReadOnlyDTO created = sessionService.createSession(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * Το πρόγραμμα σε ένα χρονικό διάστημα.
     * Αν δεν δοθούν from/to, επιστρέφει τις επόμενες 7 ημέρες από σήμερα.
     * Μορφή ημερομηνίας: 2026-12-21T00:00:00
     */
    @Operation(summary = "Πρόγραμμα μαθημάτων (προεπιλογή: επόμενες 7 ημέρες)")
    @GetMapping
    public ResponseEntity<List<ClassSessionReadOnlyDTO>> getSchedule(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        LocalDateTime start = (from != null) ? from : LocalDate.now().atStartOfDay();
        LocalDateTime end = (to != null) ? to : start.plusDays(7);

        return ResponseEntity.ok(sessionService.getSchedule(start, end));
    }

    @Operation(summary = "Εύρεση μαθήματος με id")
    @GetMapping("/{id}")
    public ResponseEntity<ClassSessionReadOnlyDTO> getSessionById(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    @Operation(summary = "Μαθήματα ενός trainer")
    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<List<ClassSessionReadOnlyDTO>> getSessionsByTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(sessionService.getSessionsByTrainer(trainerId));
    }
}