package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;
import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.MembershipInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.Membership;
import gr.aueb.cf.gympro.model.MembershipPlan;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.MembershipPlanRepository;
import gr.aueb.cf.gympro.repository.MembershipRepository;
import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για τις συνδρομές μελών.
 * Εδώ ελέγχονται οι κανόνες 7 (όχι επικαλυπτόμενες συνδρομές) και 8 (υπολογισμός λήξης).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MembershipServiceImpl implements IMembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final Mapper mapper;

    @Override
    @Transactional
    public MembershipReadOnlyDTO createMembership(MembershipInsertDTO dto) {
        // 1. Το μέλος πρέπει να υπάρχει
        User member = userRepository.findById(dto.memberId())
                .orElseThrow(() -> new AppObjectNotFoundException("User",
                        "Δεν βρέθηκε χρήστης με id " + dto.memberId()));

        // 2. ...και να έχει ρόλο MEMBER (συνδρομή σε trainer ή admin δεν έχει νόημα)
        if (member.getRole() != Role.MEMBER) {
            throw new AppBusinessRuleException("Membership",
                    "Ο χρήστης " + member.getUsername() + " δεν είναι μέλος του γυμναστηρίου");
        }

        // 3. Το πακέτο πρέπει να υπάρχει
        MembershipPlan plan = planRepository.findById(dto.planId())
                .orElseThrow(() -> new AppObjectNotFoundException("MembershipPlan",
                        "Δεν βρέθηκε πακέτο συνδρομής με id " + dto.planId()));

        // 4. ...και να είναι ενεργό
        if (!plan.getActive()) {
            throw new AppBusinessRuleException("Membership",
                    "Το πακέτο '" + plan.getName() + "' δεν διατίθεται πλέον για νέες συνδρομές");
        }

        // 5. Κανόνας 8: υπολογισμός λήξης. Το "- 1" γιατί η ημέρα έναρξης μετράει κι αυτή:
        //    πακέτο 30 ημερών από 1/1 → λήξη 30/1 (1/1 έως και 30/1 = 30 ημέρες)
        LocalDate startDate = dto.startDate();
        LocalDate endDate = startDate.plusDays(plan.getDurationDays() - 1);

        // 6. Κανόνας 7: όχι δεύτερη ενεργή συνδρομή που επικαλύπτεται χρονικά
        long overlapping = membershipRepository.countOverlapping(
                member.getId(), MembershipStatus.ACTIVE, startDate, endDate);
        if (overlapping > 0) {
            throw new AppBusinessRuleException("Membership",
                    "Το μέλος έχει ήδη ενεργή συνδρομή που επικαλύπτεται με το διάστημα "
                            + startDate + " έως " + endDate);
        }

        // 7. Δημιουργία και αποθήκευση
        Membership membership = Membership.builder()
                .member(member)
                .plan(plan)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        Membership savedMembership = membershipRepository.save(membership);
        log.info("Δημιουργήθηκε συνδρομή {} για το μέλος '{}' ({} έως {})",
                savedMembership.getId(), member.getUsername(), startDate, endDate);

        return mapper.mapToMembershipReadOnlyDTO(savedMembership);
    }

    @Override
    @Transactional
    public MembershipReadOnlyDTO cancelMembership(Long id) {
        Membership membership = findMembershipOrThrow(id);

        if (membership.getStatus() == MembershipStatus.CANCELLED) {
            throw new AppBusinessRuleException("Membership", "Η συνδρομή έχει ήδη ακυρωθεί");
        }

        membership.setStatus(MembershipStatus.CANCELLED);
        Membership updatedMembership = membershipRepository.save(membership);
        log.info("Ακυρώθηκε η συνδρομή με id {}", id);

        return mapper.mapToMembershipReadOnlyDTO(updatedMembership);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipReadOnlyDTO getMembershipById(Long id) {
        return mapper.mapToMembershipReadOnlyDTO(findMembershipOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipReadOnlyDTO> getMembershipsByMember(Long memberId) {
        if (!userRepository.existsById(memberId)) {
            throw new AppObjectNotFoundException("User", "Δεν βρέθηκε χρήστης με id " + memberId);
        }

        return membershipRepository.findAllByMemberIdOrderByStartDateDesc(memberId)
                .stream()
                .map(mapper::mapToMembershipReadOnlyDTO)
                .toList();
    }

    /** Βρίσκει μια συνδρομή από το id της, αλλιώς πετάει σφάλμα "δεν βρέθηκε" (404). */
    private Membership findMembershipOrThrow(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new AppObjectNotFoundException("Membership",
                        "Δεν βρέθηκε συνδρομή με id " + id));
    }
}