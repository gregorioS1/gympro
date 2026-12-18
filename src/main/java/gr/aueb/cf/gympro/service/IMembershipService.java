package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.MembershipInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τις συνδρομές των μελών.
 */
public interface IMembershipService {

    /** Νέα συνδρομή για ένα μέλος (από τον admin), με όλους τους ελέγχους κανόνων. */
    MembershipReadOnlyDTO createMembership(MembershipInsertDTO dto);

    /** Ακύρωση ενεργής συνδρομής. */
    MembershipReadOnlyDTO cancelMembership(Long id);

    MembershipReadOnlyDTO getMembershipById(Long id);

    /** Το ιστορικό συνδρομών ενός μέλους, από την πιο πρόσφατη. */
    List<MembershipReadOnlyDTO> getMembershipsByMember(Long memberId);
}