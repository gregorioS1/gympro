package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.dto.UserInsertDTO;
import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τους χρήστες.
 */
public interface IUserService {

    /** Δημόσια εγγραφή νέου μέλους. Ο ρόλος είναι πάντα MEMBER. */
    UserReadOnlyDTO registerMember(UserInsertDTO dto);

    /** Δημιουργία λογαριασμού trainer (μόνο από τον admin). */
    UserReadOnlyDTO createTrainer(UserInsertDTO dto);

    /** Επιστρέφει έναν χρήστη από το id του. */
    UserReadOnlyDTO getUserById(Long id);

    /** Επιστρέφει όλους τους χρήστες με συγκεκριμένο ρόλο (π.χ. όλους τους trainers). */
    List<UserReadOnlyDTO> getUsersByRole(Role role);
}