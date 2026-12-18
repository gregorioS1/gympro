package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.exceptions.AppObjectAlreadyExistsException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.MembershipPlanInsertDTO;
import gr.aueb.cf.gympro.dto.MembershipPlanReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.MembershipPlan;
import gr.aueb.cf.gympro.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για τα πακέτα συνδρομών.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MembershipPlanServiceImpl implements IMembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final Mapper mapper;

    @Override
    @Transactional
    public MembershipPlanReadOnlyDTO createPlan(MembershipPlanInsertDTO dto) {
        if (planRepository.existsByName(dto.name())) {
            throw new AppObjectAlreadyExistsException("MembershipPlan",
                    "Υπάρχει ήδη πακέτο με όνομα " + dto.name());
        }

        MembershipPlan savedPlan = planRepository.save(mapper.mapToMembershipPlanEntity(dto));
        log.info("Δημιουργήθηκε πακέτο '{}' με id {}", savedPlan.getName(), savedPlan.getId());

        return mapper.mapToMembershipPlanReadOnlyDTO(savedPlan);
    }

    @Override
    @Transactional
    public MembershipPlanReadOnlyDTO updatePlan(Long id, MembershipPlanInsertDTO dto) {
        MembershipPlan plan = findPlanOrThrow(id);

        // Το όνομα πρέπει να μην το έχει ΑΛΛΟ πακέτο (το ίδιο πακέτο μπορεί να το κρατήσει)
        if (planRepository.existsByNameAndIdNot(dto.name(), id)) {
            throw new AppObjectAlreadyExistsException("MembershipPlan",
                    "Υπάρχει ήδη πακέτο με όνομα " + dto.name());
        }

        plan.setName(dto.name());
        plan.setDescription(dto.description());
        plan.setDurationDays(dto.durationDays());
        plan.setPrice(dto.price());

        // Το save() κάνει UPDATE, επειδή το πακέτο έχει ήδη id
        MembershipPlan updatedPlan = planRepository.save(plan);
        log.info("Ενημερώθηκε το πακέτο με id {}", id);

        return mapper.mapToMembershipPlanReadOnlyDTO(updatedPlan);
    }

    @Override
    @Transactional
    public MembershipPlanReadOnlyDTO deactivatePlan(Long id) {
        MembershipPlan plan = findPlanOrThrow(id);

        // Soft delete: δεν διαγράφουμε το πακέτο, γιατί μπορεί να το χρησιμοποιούν υπάρχουσες συνδρομές
        plan.setActive(false);

        MembershipPlan updatedPlan = planRepository.save(plan);
        log.info("Απενεργοποιήθηκε το πακέτο με id {}", id);

        return mapper.mapToMembershipPlanReadOnlyDTO(updatedPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanReadOnlyDTO getPlanById(Long id) {
        return mapper.mapToMembershipPlanReadOnlyDTO(findPlanOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanReadOnlyDTO> getAllPlans() {
        return planRepository.findAll()
                .stream()
                .map(mapper::mapToMembershipPlanReadOnlyDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanReadOnlyDTO> getActivePlans() {
        return planRepository.findAllByActiveTrue()
                .stream()
                .map(mapper::mapToMembershipPlanReadOnlyDTO)
                .toList();
    }

    /**
     * Βρίσκει ένα πακέτο από το id του, αλλιώς πετάει σφάλμα "δεν βρέθηκε" (404).
     * Χρησιμοποιείται από όλες τις μεθόδους που δουλεύουν με υπάρχον πακέτο.
     */
    private MembershipPlan findPlanOrThrow(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new AppObjectNotFoundException("MembershipPlan",
                        "Δεν βρέθηκε πακέτο συνδρομής με id " + id));
    }
}