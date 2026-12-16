package gr.aueb.cf.gympro.repository;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;
import gr.aueb.cf.gympro.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Πρόσβαση στη βάση για τις συνδρομές μελών (πίνακας memberships).
 */
@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {

    /**
     * Όλες οι συνδρομές ενός μέλους, από την πιο πρόσφατη προς την παλαιότερη.
     * Το "MemberId" σημαίνει: πεδίο member → πεδίο id (δηλαδή η στήλη member_id).
     * Χρησιμοποιείται και για τον έλεγχο κράτησης, μέσω της Membership.coversDate().
     */
    List<Membership> findAllByMemberIdOrderByStartDateDesc(Long memberId);

    /**
     * Κανόνας: ένα μέλος δεν μπορεί να έχει δύο ενεργές συνδρομές που επικαλύπτονται.
     * Δύο διαστήματα επικαλύπτονται όταν: υπάρχουσα.αρχή <= νέα.λήξη ΚΑΙ υπάρχουσα.λήξη >= νέα.αρχή.
     *
     * @return πόσες ενεργές συνδρομές του μέλους επικαλύπτονται με το διάστημα (0 = καμία)
     */
    @Query("""
            SELECT COUNT(m) FROM Membership m
            WHERE m.member.id = :memberId
              AND m.status = :status
              AND m.startDate <= :endDate
              AND m.endDate >= :startDate
            """)
    long countOverlapping(@Param("memberId") Long memberId,
                          @Param("status") MembershipStatus status,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate);
}