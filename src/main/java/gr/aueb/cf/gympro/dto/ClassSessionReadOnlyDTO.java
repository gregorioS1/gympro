package gr.aueb.cf.gympro.dto;

import java.time.LocalDateTime;

/**
 * Τα στοιχεία ενός μαθήματος του προγράμματος όπως τα επιστρέφει το API,
 * μαζί με τις ελεύθερες θέσεις (χωρητικότητα μείον ενεργές κρατήσεις).
 */
public record ClassSessionReadOnlyDTO(
        Long id,
        Long classTypeId,
        String classTypeName,
        Long trainerId,
        String trainerFullName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String room,
        Integer capacity,
        Integer availableSpots
) {
}