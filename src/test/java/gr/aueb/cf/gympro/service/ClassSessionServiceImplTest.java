package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppBusinessRuleException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.ClassSessionInsertDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.ClassSession;
import gr.aueb.cf.gympro.model.ClassType;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.BookingRepository;
import gr.aueb.cf.gympro.repository.ClassSessionRepository;
import gr.aueb.cf.gympro.repository.ClassTypeRepository;
import gr.aueb.cf.gympro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests για τον ClassSessionServiceImpl:
 * κανόνας 5 (ο trainer δεν έχει επικαλυπτόμενα μαθήματα) και υπολογισμός endTime.
 */
@ExtendWith(MockitoExtension.class)
class ClassSessionServiceImplTest {

    @Mock private ClassSessionRepository sessionRepository;
    @Mock private ClassTypeRepository classTypeRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookingRepository bookingRepository;
    @Mock private Mapper mapper;

    @InjectMocks
    private ClassSessionServiceImpl sessionService;

    private ClassType yoga;
    private User trainer;
    private final LocalDateTime start = LocalDateTime.of(2027, 1, 10, 18, 0);
    private final ClassSessionInsertDTO insertDTO =
            new ClassSessionInsertDTO(1L, 2L, LocalDateTime.of(2027, 1, 10, 18, 0), 15, "Αίθουσα 1");

    @BeforeEach
    void setUp() {
        yoga = ClassType.builder().name("Yoga").durationMinutes(60).build();
        yoga.setId(1L);

        trainer = User.builder().username("maria").role(Role.TRAINER).build();
        trainer.setId(2L);
    }

    @Test
    @DisplayName("Νέο μάθημα: endTime = startTime + διάρκεια είδους (18:00 + 60' → 19:00)")
    void createSession_success_calculatesEndTime() {
        // Given
        when(classTypeRepository.findById(1L)).thenReturn(Optional.of(yoga));
        when(userRepository.findById(2L)).thenReturn(Optional.of(trainer));
        LocalDateTime expectedEnd = LocalDateTime.of(2027, 1, 10, 19, 0);
        when(sessionRepository.countTrainerOverlapping(2L, start, expectedEnd, 0L)).thenReturn(0L);
        when(sessionRepository.save(any(ClassSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        sessionService.createSession(insertDTO);

        // Then
        ArgumentCaptor<ClassSession> captor = ArgumentCaptor.forClass(ClassSession.class);
        verify(sessionRepository).save(captor.capture());
        ClassSession saved = captor.getValue();
        assertThat(saved.getStartTime()).isEqualTo(start);
        assertThat(saved.getEndTime()).isEqualTo(expectedEnd);
        assertThat(saved.getTrainer()).isEqualTo(trainer);
        assertThat(saved.getClassType()).isEqualTo(yoga);
        assertThat(saved.getCapacity()).isEqualTo(15);
    }

    @Test
    @DisplayName("Κανόνας 5: ο trainer δεν μπορεί να έχει επικαλυπτόμενο μάθημα")
    void createSession_trainerOverlap() {
        when(classTypeRepository.findById(1L)).thenReturn(Optional.of(yoga));
        when(userRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(sessionRepository.countTrainerOverlapping(2L, start, start.plusMinutes(60), 0L)).thenReturn(1L);

        assertThatThrownBy(() -> sessionService.createSession(insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("επικαλύπτεται");

        verify(sessionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Όχι μάθημα με «trainer» που δεν έχει ρόλο TRAINER")
    void createSession_notTrainer() {
        trainer.setRole(Role.MEMBER);
        when(classTypeRepository.findById(1L)).thenReturn(Optional.of(yoga));
        when(userRepository.findById(2L)).thenReturn(Optional.of(trainer));

        assertThatThrownBy(() -> sessionService.createSession(insertDTO))
                .isInstanceOf(AppBusinessRuleException.class)
                .hasMessageContaining("δεν είναι trainer");

        verify(sessionRepository, never()).save(any());
    }

    @Test
    @DisplayName("404 όταν το είδος μαθήματος δεν υπάρχει")
    void createSession_classTypeNotFound() {
        when(classTypeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.createSession(insertDTO))
                .isInstanceOf(AppObjectNotFoundException.class);

        verify(sessionRepository, never()).save(any());
    }
}