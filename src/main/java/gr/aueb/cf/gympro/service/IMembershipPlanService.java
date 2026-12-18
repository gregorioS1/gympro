package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.MembershipPlanInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipPlanReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τα πακέτα συνδρομών.
 */
public interface IMembershipPlanService {

    /** Δημιουργία νέου πακέτου (μόνο admin). */
    MembershipPlanReadOnlyDTO createPlan(MembershipPlanInsertDTO dto);

    /** Ενημέρωση υπάρχοντος πακέτου (μόνο admin). */
    MembershipPlanReadOnlyDTO updatePlan(Long id, MembershipPlanInsertDTO dto);

    /** Απενεργοποίηση πακέτου, ώστε να μη διατίθεται για νέες συνδρομές (μόνο admin). */
    MembershipPlanReadOnlyDTO deactivatePlan(Long id);

    /** Ένα πακέτο από το id του. */
    MembershipPlanReadOnlyDTO getPlanById(Long id);

    /** Όλα τα πακέτα, ενεργά και ανενεργά (για τον admin). */
    List<MembershipPlanReadOnlyDTO> getAllPlans();

    /** Μόνο τα ενεργά πακέτα (για τα μέλη). */
    List<MembershipPlanReadOnlyDTO> getActivePlans();
}