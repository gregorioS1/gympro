package gr.aueb.cf.gympro.dto;

import java.math.BigDecimal;

/**
 * Τα στοιχεία ενός πακέτου συνδρομής όπως τα επιστρέφει το API.
 */
public record MembershipPlanReadOnlyDTO(
        Long id,
        String name,
        String description,
        Integer durationDays,
        BigDecimal price,
        Boolean active
) {
}