package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.model.ClassType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Πρόσβαση στη βάση για τα είδη μαθημάτων (πίνακας class_types).
 */
@Repository
public interface ClassTypeRepository extends JpaRepository<ClassType, Long> {

    /** Έλεγχος ότι δεν υπάρχει ήδη είδος μαθήματος με το ίδιο όνομα. */
    boolean existsByName(String name);

    /** Για την ενημέρωση: υπάρχει ΑΛΛΟ είδος (με διαφορετικό id) με αυτό το όνομα; */
    boolean existsByNameAndIdNot(String name, Long id);
}