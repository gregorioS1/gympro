package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.model.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Πρόσβαση στη βάση για τα προγραμματισμένα μαθήματα (πίνακας class_sessions).
 */
@Repository
public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {

    /**
     * Το πρόγραμμα: όλα τα μαθήματα που ξεκινούν μέσα σε ένα χρονικό διάστημα,
     * ταξινομημένα κατά ώρα έναρξης. Το "Between" αντιστοιχεί στο SQL BETWEEN.
     */
    List<ClassSession> findAllByStartTimeBetweenOrderByStartTimeAsc(LocalDateTime from, LocalDateTime to);

    /** Όλα τα μαθήματα ενός trainer, ταξινομημένα κατά ώρα έναρξης. */
    List<ClassSession> findAllByTrainerIdOrderByStartTimeAsc(Long trainerId);

    /**
     * Αν υπάρχει έστω και ένα μάθημα στο πρόγραμμα με αυτό το είδος.
     * Χρησιμοποιείται πριν τη διαγραφή ενός είδους μαθήματος.
     * SQL: SELECT COUNT(*) > 0 FROM class_sessions WHERE class_type_id = ?
     */
    boolean existsByClassTypeId(Long classTypeId);

    /**
     * Κανόνας: ένας trainer δεν μπορεί να έχει μαθήματα που επικαλύπτονται χρονικά.
     * Χρησιμοποιούμε < και > (όχι <= και >=), ώστε ένα μάθημα που τελειώνει στις 19:00
     * και ένα που ξεκινά στις 19:00 να μη θεωρούνται σύγκρουση.
     *
     * @param excludeId το id του μαθήματος που τροποποιείται, ώστε να μη συγκριθεί με τον εαυτό του
     *                  (για νέο μάθημα περνάμε 0, αφού τα ids ξεκινούν από το 1)
     * @return πόσα μαθήματα του trainer συγκρούονται με το διάστημα (0 = κανένα)
     */
    @Query("""
            SELECT COUNT(s) FROM ClassSession s
            WHERE s.trainer.id = :trainerId
              AND s.id <> :excludeId
              AND s.startTime < :endTime
              AND s.endTime > :startTime
            """)
    long countTrainerOverlapping(@Param("trainerId") Long trainerId,
                                 @Param("startTime") LocalDateTime startTime,
                                 @Param("endTime") LocalDateTime endTime,
                                 @Param("excludeId") Long excludeId);
}