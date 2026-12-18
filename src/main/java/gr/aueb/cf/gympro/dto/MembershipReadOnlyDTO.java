package gr.aueb.cf.gympro.dto;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;

import java.time.LocalDate;

/**
 * Τα στοιχεία μιας συνδρομής όπως τα επιστρέφει το API.
 * Περιέχει και το όνομα του μέλους και του πακέτου, ώστε ο client να μη χρειάζεται επιπλέον αιτήματα.
 */
public record MembershipReadOnlyDTO(
        Long id,
        Long memberId,
        String memberFullName,
        Long planId,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status
) {
}