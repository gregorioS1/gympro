package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.BookingStatus;
import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectAlreadyExistsException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotAuthorizedException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.BookingInsertDTO;
import gr.aueb.cf.gympro.dto.BookingReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.Booking;
import gr.aueb.cf.gympro.model.ClassSession;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.BookingRepository;
import gr.aueb.cf.gympro.repository.ClassSessionRepository;
import gr.aueb.cf.gympro.repository.MembershipRepository;
import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για τις κρατήσεις.
 * Εδώ ελέγχονται οι κανόνες 1 (όχι κράτηση σε μάθημα που ξεκίνησε), 2 (γεμάτο μάθημα),
 * 3 (μία ενεργή κράτηση ανά μέλος ανά μάθημα), 4 (ακύρωση έως 2 ώρες πριν)
 * και 6 (ενεργή συνδρομή που καλύπτει την ημερομηνία του μαθήματος).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements IBookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ClassSessionRepository sessionRepository;
    private final MembershipRepository membershipRepository;
    private final Mapper mapper;

    @Override
    @Transactional
    public BookingReadOnlyDTO bookSession(Long memberId, BookingInsertDTO dto) {
        // 1. Το μέλος πρέπει να υπάρχει και να έχει ρόλο MEMBER
        //    (το memberId έρχεται από το token, όχι από τον client)
        User member = userRepository.findById(memberId)
                .orElseThrow(() -> new AppObjectNotFoundException("User",
                        "Δεν βρέθηκε χρήστης με id " + memberId));

        if (member.getRole() != Role.MEMBER) {
            throw new AppBusinessRuleException("Booking", "Μόνο τα μέλη μπορούν να κάνουν κράτηση");
        }

        // 2. Το μάθημα πρέπει να υπάρχει
        ClassSession session = sessionRepository.findById(dto.sessionId())
                .orElseThrow(() -> new AppObjectNotFoundException("ClassSession",
                        "Δεν βρέθηκε μάθημα με id " + dto.sessionId()));

        // 3. Κανόνας 1: όχι κράτηση σε μάθημα που έχει ήδη ξεκινήσει ή τελειώσει
        if (!LocalDateTime.now().isBefore(session.getStartTime())) {
            throw new AppBusinessRuleException("Booking", "Το μάθημα έχει ήδη ξεκινήσει ή ολοκληρωθεί");
        }

        // 4. Κανόνας 6: χρειάζεται ενεργή συνδρομή που καλύπτει τη ΜΕΡΑ του μαθήματος.
        //    Η λογική του ελέγχου βρίσκεται μέσα στο entity: Membership.coversDate() (DDD)
        LocalDate sessionDate = session.getStartTime().toLocalDate();
        boolean hasValidMembership = membershipRepository
                .findAllByMemberIdOrderByStartDateDesc(member.getId())
                .stream()
                .anyMatch(membership -> membership.coversDate(sessionDate));

        if (!hasValidMembership) {
            throw new AppBusinessRuleException("Booking",
                    "Δεν υπάρχει ενεργή συνδρομή που να καλύπτει την ημερομηνία του μαθήματος (" + sessionDate + ")");
        }

        // 5. Κανόνας 3: μία ενεργή κράτηση ανά μέλος ανά μάθημα
        if (bookingRepository.existsByMemberIdAndSessionIdAndStatus(
                member.getId(), session.getId(), BookingStatus.BOOKED)) {
            throw new AppObjectAlreadyExistsException("Booking", "Υπάρχει ήδη ενεργή κράτηση σε αυτό το μάθημα");
        }

        // 6. Κανόνας 2: το μάθημα δεν πρέπει να είναι γεμάτο
        long bookedCount = bookingRepository.countBySessionIdAndStatus(session.getId(), BookingStatus.BOOKED);
        if (bookedCount >= session.getCapacity()) {
            throw new AppBusinessRuleException("Booking", "Το μάθημα είναι γεμάτο");
        }

        // 7. Δημιουργία και αποθήκευση (η κατάσταση ξεκινά ως BOOKED από το @Builder.Default)
        Booking booking = Booking.builder()
                .member(member)
                .session(session)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Το μέλος '{}' έκλεισε θέση στο μάθημα {} (κράτηση {})",
                member.getUsername(), session.getId(), savedBooking.getId());

        return mapper.mapToBookingReadOnlyDTO(savedBooking);
    }

    @Override
    @Transactional
    public BookingReadOnlyDTO cancelBooking(Long id, Long currentUserId) {
        Booking booking = findBookingOrThrow(id);

        // 1. Ένα μέλος ακυρώνει μόνο τις ΔΙΚΕΣ του κρατήσεις
        if (!booking.getMember().getId().equals(currentUserId)) {
            throw new AppObjectNotAuthorizedException("Booking",
                    "Μπορείτε να ακυρώσετε μόνο τις δικές σας κρατήσεις");
        }

        // 2. Κανόνας 4: η λογική βρίσκεται μέσα στο entity: Booking.canBeCancelled() (DDD)
        if (!booking.canBeCancelled(LocalDateTime.now())) {
            String reason = (booking.getStatus() != BookingStatus.BOOKED)
                    ? "Η κράτηση δεν είναι ενεργή"
                    : "Η ακύρωση επιτρέπεται έως 2 ώρες πριν από την έναρξη του μαθήματος";
            throw new AppBusinessRuleException("Booking", reason);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Ακυρώθηκε η κράτηση {}", id);

        return mapper.mapToBookingReadOnlyDTO(updatedBooking);
    }

    @Override
    @Transactional
    public BookingReadOnlyDTO markAttended(Long id) {
        Booking booking = findBookingOrThrow(id);

        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new AppBusinessRuleException("Booking",
                    "Μόνο ενεργή κράτηση μπορεί να σημειωθεί ως παρουσία");
        }

        if (LocalDateTime.now().isBefore(booking.getSession().getStartTime())) {
            throw new AppBusinessRuleException("Booking",
                    "Η παρουσία σημειώνεται μόνο αφού ξεκινήσει το μάθημα");
        }

        booking.setStatus(BookingStatus.ATTENDED);
        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Σημειώθηκε παρουσία για την κράτηση {}", id);

        return mapper.mapToBookingReadOnlyDTO(updatedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingReadOnlyDTO> getBookingsByMember(Long memberId) {
        if (!userRepository.existsById(memberId)) {
            throw new AppObjectNotFoundException("User", "Δεν βρέθηκε χρήστης με id " + memberId);
        }

        return bookingRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .map(mapper::mapToBookingReadOnlyDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingReadOnlyDTO> getBookingsBySession(Long sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new AppObjectNotFoundException("ClassSession", "Δεν βρέθηκε μάθημα με id " + sessionId);
        }

        return bookingRepository.findAllBySessionId(sessionId)
                .stream()
                .map(mapper::mapToBookingReadOnlyDTO)
                .toList();
    }

    /** Βρίσκει μια κράτηση από το id της, αλλιώς πετάει σφάλμα "δεν βρέθηκε" (404). */
    private Booking findBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new AppObjectNotFoundException("Booking",
                        "Δεν βρέθηκε κράτηση με id " + id));
    }
}