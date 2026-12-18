package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.BookingStatus;
import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectInvalidArgumentException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.ClassSessionInsertDTO;
import gr.aueb.cf.gympro.dto.ClassSessionReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.ClassSession;
import gr.aueb.cf.gympro.model.ClassType;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.BookingRepository;
import gr.aueb.cf.gympro.repository.ClassSessionRepository;
import gr.aueb.cf.gympro.repository.ClassTypeRepository;
import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για το πρόγραμμα μαθημάτων.
 * Εδώ ελέγχεται ο κανόνας 5 (ο trainer δεν μπορεί να έχει μαθήματα που επικαλύπτονται).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassSessionServiceImpl implements IClassSessionService {

    private final ClassSessionRepository sessionRepository;
    private final ClassTypeRepository classTypeRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final Mapper mapper;

    @Override
    @Transactional
    public ClassSessionReadOnlyDTO createSession(ClassSessionInsertDTO dto) {
        // 1. Το είδος μαθήματος πρέπει να υπάρχει
        ClassType classType = classTypeRepository.findById(dto.classTypeId())
                .orElseThrow(() -> new AppObjectNotFoundException("ClassType",
                        "Δεν βρέθηκε είδος μαθήματος με id " + dto.classTypeId()));

        // 2. Ο trainer πρέπει να υπάρχει...
        User trainer = userRepository.findById(dto.trainerId())
                .orElseThrow(() -> new AppObjectNotFoundException("User",
                        "Δεν βρέθηκε χρήστης με id " + dto.trainerId()));

        // ...και να έχει ρόλο TRAINER (αυτό η βάση δεν μπορεί να το ελέγξει, μόνο ότι ο χρήστης υπάρχει)
        if (trainer.getRole() != Role.TRAINER) {
            throw new AppBusinessRuleException("ClassSession",
                    "Ο χρήστης " + trainer.getUsername() + " δεν είναι trainer");
        }

        // 3. Η ώρα λήξης υπολογίζεται από τη διάρκεια του είδους μαθήματος
        LocalDateTime startTime = dto.startTime();
        LocalDateTime endTime = startTime.plusMinutes(classType.getDurationMinutes());

        // 4. Κανόνας 5: ο trainer δεν μπορεί να έχει άλλο μάθημα την ίδια ώρα
        //    (για νέο μάθημα περνάμε excludeId = 0, αφού κανένα id στη βάση δεν είναι 0)
        long overlapping = sessionRepository.countTrainerOverlapping(trainer.getId(), startTime, endTime, 0L);
        if (overlapping > 0) {
            throw new AppBusinessRuleException("ClassSession",
                    "Ο trainer έχει ήδη μάθημα που επικαλύπτεται με το διάστημα "
                            + startTime + " έως " + endTime);
        }

        // 5. Δημιουργία και αποθήκευση
        ClassSession session = ClassSession.builder()
                .classType(classType)
                .trainer(trainer)
                .startTime(startTime)
                .endTime(endTime)
                .capacity(dto.capacity())
                .room(dto.room())
                .build();

        ClassSession savedSession = sessionRepository.save(session);
        log.info("Δημιουργήθηκε μάθημα {} ({}) στις {}", savedSession.getId(), classType.getName(), startTime);

        // Νέο μάθημα → δεν έχει ακόμα κρατήσεις
        return mapper.mapToClassSessionReadOnlyDTO(savedSession, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassSessionReadOnlyDTO getSessionById(Long id) {
        ClassSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new AppObjectNotFoundException("ClassSession",
                        "Δεν βρέθηκε μάθημα με id " + id));
        return toDTO(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSessionReadOnlyDTO> getSchedule(LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new AppObjectInvalidArgumentException("ClassSession",
                    "Η αρχή του διαστήματος πρέπει να είναι πριν από το τέλος");
        }

        return sessionRepository.findAllByStartTimeBetweenOrderByStartTimeAsc(from, to)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSessionReadOnlyDTO> getSessionsByTrainer(Long trainerId) {
        if (!userRepository.existsById(trainerId)) {
            throw new AppObjectNotFoundException("User", "Δεν βρέθηκε χρήστης με id " + trainerId);
        }

        return sessionRepository.findAllByTrainerIdOrderByStartTimeAsc(trainerId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Μετατρέπει ένα μάθημα σε DTO, μετρώντας πρώτα τις ενεργές κρατήσεις του
     * (για να υπολογιστούν οι ελεύθερες θέσεις).
     */
    private ClassSessionReadOnlyDTO toDTO(ClassSession session) {
        long bookedCount = bookingRepository.countBySessionIdAndStatus(session.getId(), BookingStatus.BOOKED);
        return mapper.mapToClassSessionReadOnlyDTO(session, bookedCount);
    }
}