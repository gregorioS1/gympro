package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectAlreadyExistsException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.ClassTypeInsertDTO;
import gr.aueb.cf.gympro.dto.ClassTypeReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.ClassType;
import gr.aueb.cf.gympro.repository.ClassSessionRepository;
import gr.aueb.cf.gympro.repository.ClassTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για τα είδη μαθημάτων.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassTypeServiceImpl implements IClassTypeService {

    private final ClassTypeRepository classTypeRepository;
    private final ClassSessionRepository classSessionRepository;
    private final Mapper mapper;

    @Override
    @Transactional
    public ClassTypeReadOnlyDTO createClassType(ClassTypeInsertDTO dto) {
        if (classTypeRepository.existsByName(dto.name())) {
            throw new AppObjectAlreadyExistsException("ClassType",
                    "Υπάρχει ήδη είδος μαθήματος με όνομα " + dto.name());
        }

        ClassType savedClassType = classTypeRepository.save(mapper.mapToClassTypeEntity(dto));
        log.info("Δημιουργήθηκε είδος μαθήματος '{}' με id {}", savedClassType.getName(), savedClassType.getId());

        return mapper.mapToClassTypeReadOnlyDTO(savedClassType);
    }

    @Override
    @Transactional
    public ClassTypeReadOnlyDTO updateClassType(Long id, ClassTypeInsertDTO dto) {
        ClassType classType = findClassTypeOrThrow(id);

        if (classTypeRepository.existsByNameAndIdNot(dto.name(), id)) {
            throw new AppObjectAlreadyExistsException("ClassType",
                    "Υπάρχει ήδη είδος μαθήματος με όνομα " + dto.name());
        }

        classType.setName(dto.name());
        classType.setDescription(dto.description());
        classType.setDurationMinutes(dto.durationMinutes());

        ClassType updatedClassType = classTypeRepository.save(classType);
        log.info("Ενημερώθηκε το είδος μαθήματος με id {}", id);

        return mapper.mapToClassTypeReadOnlyDTO(updatedClassType);
    }

    @Override
    @Transactional
    public void deleteClassType(Long id) {
        ClassType classType = findClassTypeOrThrow(id);

        // Δεν επιτρέπουμε διαγραφή αν υπάρχουν μαθήματα στο πρόγραμμα με αυτό το είδος
        // (αλλιώς η βάση θα την απέρριπτε λόγω του foreign key class_type_id)
        if (classSessionRepository.existsByClassTypeId(id)) {
            throw new AppBusinessRuleException("ClassType",
                    "Το είδος μαθήματος '" + classType.getName()
                            + "' χρησιμοποιείται σε μαθήματα του προγράμματος και δεν μπορεί να διαγραφεί");
        }

        classTypeRepository.delete(classType);
        log.info("Διαγράφηκε το είδος μαθήματος με id {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassTypeReadOnlyDTO getClassTypeById(Long id) {
        return mapper.mapToClassTypeReadOnlyDTO(findClassTypeOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassTypeReadOnlyDTO> getAllClassTypes() {
        return classTypeRepository.findAll()
                .stream()
                .map(mapper::mapToClassTypeReadOnlyDTO)
                .toList();
    }

    /** Βρίσκει ένα είδος μαθήματος από το id του, αλλιώς πετάει σφάλμα "δεν βρέθηκε" (404). */
    private ClassType findClassTypeOrThrow(Long id) {
        return classTypeRepository.findById(id)
                .orElseThrow(() -> new AppObjectNotFoundException("ClassType",
                        "Δεν βρέθηκε είδος μαθήματος με id " + id));
    }
}