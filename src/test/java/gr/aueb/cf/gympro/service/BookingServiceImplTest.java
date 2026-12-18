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
import gr.aueb.cf.gympro.model.Membership;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.BookingRepository;
import gr.aueb.cf.gympro.repository.ClassSessionRepository;
import gr.aueb.cf.gympro.repository.MembershipRepository;
import gr.aueb.cf.gympro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests για τον BookingServiceImpl.
 * <p>
 * Δεν χρησιμοποιείται βάση ούτε Spring: τα repositories και ο Mapper είναι «ψεύτικα» (mocks)
 * του Mockito, και εμείς ορίζουμε τι απαντούν. Έτσι ελέγχουμε ΜΟΝΟ τους κανόνες του service.
 * <p>
 * Κάθε test ακολουθεί το μοτίβο Given (σενάριο) / When (κλήση) / Then (έλεγχος).
 */
@ExtendWith(MockitoExtension.class)     // ενεργοποιεί το Mockito στο JUnit 5
class BookingServiceImplTest {

    // ===== Τα «ψεύτικα» εξαρτήματα (mocks) =====
    @Mock private BookingRepository bookingRepository;
    @Mock private UserRepository userRepository;
    @Mock private ClassSessionRepository sessionRepository;
    @Mock private MembershipRepository membershipRepository;
    @Mock private Mapper mapper;

    // Ο πραγματικός service που ελέγχουμε· το Mockito του «βάζει» τα mocks στον constructor
    @InjectMocks
    private BookingServiceImpl bookingService;

    // ===== Κοινά δεδομένα για όλα τα tests =====
    private User member;
    private ClassSession session;
    private Membership validMembership;
    private final BookingInsertDTO insertDTO = new BookingInsertDTO(1L);

    /** Τρέχει ΠΡΙΝ από κάθε test, ώστε κάθε test να ξεκινά με «καθαρά» δεδομένα. */
    @BeforeEach
    void setUp() {
        member = User.builder()
                .username("nikos").firstName("Νίκος").lastName("Γεωργίου")
                .role(Role.MEMBER)
                .build();
        member.setId(3L);   // το id είναι στο AbstractEntity, οπότε το βάζουμε με setter

        // Μάθημα σε 3 μέρες, με 10 θέσεις
        LocalDateTime start = LocalDateTime.now().plusDays(3);
        session = ClassSession.builder()
                .startTime(start).endTime(start.plusHours(1))
                .capacity(10)
                .build();
        session.setId(1L);

        // Ενεργή συνδρομή 30 ημερών από σήμερα: καλύπτει το μάθημα
        validMembership = Membership.builder()
                .member(member)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(29))
                .build();
    }

    // ========================================================================
    //                              bookSession
    // ========================================================================

    @Test
    @DisplayName("Κράτηση: επιτυχία όταν ισχύουν όλοι οι κανόνες")
    void bookSession_success() {
        // Given
        givenMemberAndSessionExist();
        when(membershipRepository.findAllByMemberIdOrderByStartDateDesc(3L)).thenReturn(List.of(validMembership));
        when(bookingRepository.existsByMemberIdAndSessionIdAndStatus(3L, 1L, BookingStatus.BOOKED)).thenReturn(false);
        when(bookingRepository.countBySessionIdAndStatus(1L, BookingStatus.BOOKED)).thenReturn(5L);
        // το save επιστρέφει ό,τι του δόθηκε (όπως θα έκανε η βάση)
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
        BookingReadOnlyDTO expected = sampleDTO(BookingStatus.BOOKED);
        when(mapper.mapToBookingReadOnlyDTO(any(Booking.class))).thenReturn(expected);

        // When
        BookingReadOnlyDTO result = bookingService.bookSession(3L, insertDTO);

        // Then: επιστράφηκε το DTO...
        assertThat(result).isEqualTo(expected);

        // ...και αποθηκεύτηκε η σωστή κράτηση. Το ArgumentCaptor «πιάνει» ό,τι πέρασε στο save.
        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        Booking saved = captor.getValue();
        assertThat(saved.getMember()).isEqualTo(member);
        assertThat(saved.getSession()).isEqualTo(session);
        assertThat(saved.getStatus()).isEqualTo(BookingStatus.BOOKED);
    }

    @Test
    @DisplayName("Κράτηση: 404 όταν ο χρήστης δεν υπάρχει")
    void bookSession_userNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.bookSession(99L, insertDTO))
                .isInstanceOf(AppObjectNotFoundException.class)
                .hasMessageContaining("99");

        verify(bookingRepository, never()).save(any());   // τίποτα δεν αποθηκεύτηκε
    }

    @Test
    @DisplayName("Κράτηση: απορρίπτεται όταν ο χρήστης δεν είναι MEMBER")
    void bookSession_notMember() {
        member.setRole(Role.TRAINER);
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("Μόνο τα μέλη");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κράτηση: 404 όταν το μάθημα δεν υπάρχει")
    void bookSession_sessionNotFound() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(sessionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppObjectNotFoundException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κανόνας 1: όχι κράτηση σε μάθημα που έχει ήδη ξεκινήσει")
    void bookSession_sessionAlreadyStarted() {
        // Το μάθημα ξεκίνησε πριν από 1 ώρα: στο Swagger δεν μπορούσαμε να το δοκιμάσουμε!
        session.setStartTime(LocalDateTime.now().minusHours(1));
        givenMemberAndSessionExist();

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("έχει ήδη ξεκινήσει");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κανόνας 6: όχι κράτηση χωρίς συνδρομή που καλύπτει την ημερομηνία")
    void bookSession_noValidMembership() {
        givenMemberAndSessionExist();
        // Συνδρομή που έληξε χθες: ΔΕΝ καλύπτει το μάθημα σε 3 μέρες
        Membership expired = Membership.builder()
                .member(member)
                .startDate(LocalDate.now().minusDays(30))
                .endDate(LocalDate.now().minusDays(1))
                .build();
        when(membershipRepository.findAllByMemberIdOrderByStartDateDesc(3L)).thenReturn(List.of(expired));

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("Δεν υπάρχει ενεργή συνδρομή");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κανόνας 3: όχι δεύτερη ενεργή κράτηση στο ίδιο μάθημα")
    void bookSession_duplicateBooking() {
        givenMemberAndSessionExist();
        when(membershipRepository.findAllByMemberIdOrderByStartDateDesc(3L)).thenReturn(List.of(validMembership));
        when(bookingRepository.existsByMemberIdAndSessionIdAndStatus(3L, 1L, BookingStatus.BOOKED)).thenReturn(true);

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppObjectAlreadyExistsException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κανόνας 2: όχι κράτηση όταν το μάθημα είναι γεμάτο")
    void bookSession_classFull() {
        givenMemberAndSessionExist();
        when(membershipRepository.findAllByMemberIdOrderByStartDateDesc(3L)).thenReturn(List.of(validMembership));
        when(bookingRepository.existsByMemberIdAndSessionIdAndStatus(3L, 1L, BookingStatus.BOOKED)).thenReturn(false);
        when(bookingRepository.countBySessionIdAndStatus(1L, BookingStatus.BOOKED)).thenReturn(10L);  // 10 από 10

        assertThatThrownBy(() -> bookingService.bookSession(3L, insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("γεμάτο");

        verify(bookingRepository, never()).save(any());
    }

    // ========================================================================
    //                              cancelBooking
    // ========================================================================

    @Test
    @DisplayName("Ακύρωση: επιτυχία για δική μου κράτηση, πάνω από 2 ώρες πριν")
    void cancelBooking_success() {
        Booking booking = givenExistingBooking();
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.mapToBookingReadOnlyDTO(any(Booking.class))).thenReturn(sampleDTO(BookingStatus.CANCELLED));

        bookingService.cancelBooking(7L, 3L);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("Ακύρωση: 403 για κράτηση άλλου μέλους")
    void cancelBooking_notOwner() {
        givenExistingBooking();

        // Ο χρήστης 1 (gregory) προσπαθεί να ακυρώσει κράτηση του 3 (nikos)
        assertThatThrownBy(() -> bookingService.cancelBooking(7L, 1L))
                .isInstanceOf(AppObjectNotAuthorizedException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Κανόνας 4: όχι ακύρωση λιγότερο από 2 ώρες πριν")
    void cancelBooking_tooLate() {
        session.setStartTime(LocalDateTime.now().plusHours(1));   // ξεκινά σε 1 ώρα
        givenExistingBooking();

        assertThatThrownBy(() -> bookingService.cancelBooking(7L, 3L))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("2 ώρες");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Ακύρωση: όχι για κράτηση που είναι ήδη ακυρωμένη")
    void cancelBooking_alreadyCancelled() {
        Booking booking = givenExistingBooking();
        booking.setStatus(BookingStatus.CANCELLED);

        assertThatThrownBy(() -> bookingService.cancelBooking(7L, 3L))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("δεν είναι ενεργή");

        verify(bookingRepository, never()).save(any());
    }

    // ========================================================================
    //                     Βοηθητικές μέθοδοι (για λιγότερη επανάληψη)
    // ========================================================================

    /** Ο χρήστης 3 και το μάθημα 1 υπάρχουν στη «βάση». */
    private void givenMemberAndSessionExist() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
    }

    /** Υπάρχει η κράτηση 7 του μέλους 3 στο μάθημα 1. */
    private Booking givenExistingBooking() {
        Booking booking = Booking.builder()
                .member(member)
                .session(session)
                .build();
        booking.setId(7L);
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking));
        return booking;
    }

    /** Ένα ενδεικτικό DTO που «επιστρέφει» ο ψεύτικος Mapper. */
    private BookingReadOnlyDTO sampleDTO(BookingStatus status) {
        return new BookingReadOnlyDTO(7L, 3L, "Νίκος Γεωργίου", 1L, "Yoga",
                "Μαρία Παπαδοπούλου", session.getStartTime(), "Αίθουσα 1", status, LocalDateTime.now());
    }
}