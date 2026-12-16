package gr.aueb.cf.gympro.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Είδος μαθήματος που προσφέρει το γυμναστήριο (π.χ. Yoga, Spinning, Pilates).
 * Κάθε προγραμματισμένο μάθημα ({@link ClassSession}) ανήκει σε ένα είδος.
 */
@Entity
@Table(name = "class_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassType extends AbstractEntity {

    /** Μοναδικό όνομα του είδους, π.χ. "Yoga". */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    private String description;

    /** Προεπιλεγμένη διάρκεια του μαθήματος σε λεπτά. */
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
}