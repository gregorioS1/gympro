package gr.aueb.cf.gympro.dto;

/**
 * Τα στοιχεία ενός είδους μαθήματος όπως τα επιστρέφει το API.
 */
public record ClassTypeReadOnlyDTO(
        Long id,
        String name,
        String description,
        Integer durationMinutes
) {
}