package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.model.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Πρόσβαση στη βάση για τα πακέτα συνδρομών (πίνακας membership_plans).
 */
@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    /** Έλεγχος ότι δεν υπάρχει ήδη πακέτο με το ίδιο όνομα. */
    boolean existsByName(String name);

    /**
     * Για την ενημέρωση: υπάρχει ΑΛΛΟ πακέτο (με διαφορετικό id) με αυτό το όνομα;
     * SQL: SELECT COUNT(*) > 0 FROM membership_plans WHERE name = ? AND id <> ?
     */
    boolean existsByNameAndIdNot(String name, Long id);

    /** Μόνο τα πακέτα που διατίθενται για νέες συνδρομές. */
    List<MembershipPlan> findAllByActiveTrue();
}