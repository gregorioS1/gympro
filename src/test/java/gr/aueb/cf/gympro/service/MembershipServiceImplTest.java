package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.MembershipStatus;
import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.MembershipInsertDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.Membership;
import gr.aueb.cf.gympro.model.MembershipPlan;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.MembershipPlanRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests για τον MembershipServiceImpl:
 * κανόνας 7 (όχι επικαλυπτόμενες ενεργές συνδρομές) και κανόνας 8 (υπολογισμός endDate).
 */
@ExtendWith(MockitoExtension.class)
class MembershipServiceImplTest {

    @Mock private MembershipRepository membershipRepository;
    @Mock private UserRepository userRepository;
    @Mock private MembershipPlanRepository planRepository;
    @Mock private Mapper mapper;

    @InjectMocks
    private MembershipServiceImpl membershipService;

    private User member;
    private MembershipPlan plan;
    private final LocalDate start = LocalDate.of(2027, 1, 1);
    private final MembershipInsertDTO insertDTO = new MembershipInsertDTO(3L, 2L, LocalDate.of(2027, 1, 1));

    @BeforeEach
    void setUp() {
        member = User.builder().username("nikos").role(Role.MEMBER).build();
        member.setId(3L);

        plan = MembershipPlan.builder()
                .name("Μηνιαία").durationDays(30).price(new BigDecimal("39.00")).active(true)
                .build();
        plan.setId(2L);
    }

    @Test
    @DisplayName("Κανόνας 8: endDate = startDate + διάρκεια - 1 (30 μέρες από 1/1 → 30/1)")
    void createMembership_success_calculatesEndDate() {
        // Given
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(planRepository.findById(2L)).thenReturn(Optional.of(plan));
        LocalDate expectedEnd = LocalDate.of(2027, 1, 30);
        when(membershipRepository.countOverlapping(3L, MembershipStatus.ACTIVE, start, expectedEnd)).thenReturn(0L);
        when(membershipRepository.save(any(Membership.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        membershipService.createMembership(insertDTO);

        // Then: αποθηκεύτηκε συνδρομή με τις σωστές ημερομηνίες και status ACTIVE
        ArgumentCaptor<Membership> captor = ArgumentCaptor.forClass(Membership.class);
        verify(membershipRepository).save(captor.capture());
        Membership saved = captor.getValue();
        assertThat(saved.getStartDate()).isEqualTo(start);
        assertThat(saved.getEndDate()).isEqualTo(expectedEnd);
        assertThat(saved.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(saved.getMember()).isEqualTo(member);
        assertThat(saved.getPlan()).isEqualTo(plan);
    }

    @Test
    @DisplayName("Κανόνας 7: όχι νέα συνδρομή που επικαλύπτεται με ενεργή")
    void createMembership_overlapping() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(planRepository.findById(2L)).thenReturn(Optional.of(plan));
        when(membershipRepository.countOverlapping(3L, MembershipStatus.ACTIVE, start, LocalDate.of(2027, 1, 30)))
                .thenReturn(1L);   // υπάρχει ήδη μία

        assertThatThrownBy(() -> membershipService.createMembership(insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("επικαλύπτεται");

        verify(membershipRepository, never()).save(any());
    }

    @Test
    @DisplayName("Όχι συνδρομή σε ανενεργό πακέτο")
    void createMembership_inactivePlan() {
        plan.setActive(false);
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(planRepository.findById(2L)).thenReturn(Optional.of(plan));

        assertThatThrownBy(() -> membershipService.createMembership(insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("δεν διατίθεται");

        verify(membershipRepository, never()).save(any());
    }

    @Test
    @DisplayName("Όχι συνδρομή σε χρήστη που δεν είναι MEMBER")
    void createMembership_notMember() {
        member.setRole(Role.TRAINER);
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> membershipService.createMembership(insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("δεν είναι μέλος");

        verify(membershipRepository, never()).save(any());
    }

    @Test
    @DisplayName("404 όταν το πακέτο δεν υπάρχει")
    void createMembership_planNotFound() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(member));
        when(planRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> membershipService.createMembership(insertDTO))
                .isInstanceOf(AppObjectNotFoundException.class);

        verify(membershipRepository, never()).save(any());
    }

    @Test
    @DisplayName("Ακύρωση: όχι για συνδρομή που είναι ήδη ακυρωμένη")
    void cancelMembership_alreadyCancelled() {
        Membership membership = Membership.builder()
                .member(member).plan(plan)
                .startDate(start).endDate(LocalDate.of(2027, 1, 30))
                .status(MembershipStatus.CANCELLED)
                .build();
        when(membershipRepository.findById(5L)).thenReturn(Optional.of(membership));

        assertThatThrownBy(() -> membershipService.cancelMembership(5L))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("ήδη ακυρωθεί");

        verify(membershipRepository, never()).save(any());
    }
}