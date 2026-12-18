package gr.aueb.cf.gympro.mapper;

import gr.aueb.cf.gympro.dto.*;
import gr.aueb.cf.gympro.model.*;
import org.springframework.stereotype.Component;

/**
 * Μετατροπές ανάμεσα σε entities και DTOs.
 * Συγκεντρώνονται σε ένα σημείο, ώστε να μην επαναλαμβάνονται στα Services.
 * Ο Mapper ΔΕΝ ρωτάει τη βάση· ό,τι χρειάζεται από αυτήν του το δίνει το Service.
 */
@Component
public class Mapper {

    // ===================== User =====================

    /**
     * Από τα δεδομένα εγγραφής σε entity User.
     * Ο κωδικός (hash) και ο ρόλος ΔΕΝ ορίζονται εδώ· τα ορίζει το Service.
     * Το email αποθηκεύεται πάντα με πεζά, ώστε "Greg@Mail.com" και "greg@mail.com" να θεωρούνται ίδια.
     */
    public User mapToUserEntity(UserInsertDTO dto) {
        return User.builder()
                .username(dto.username())
                .email(dto.email().toLowerCase())
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .build();
    }

    /** Από entity User στα στοιχεία που επιστρέφει το API (χωρίς κωδικό). */
    public UserReadOnlyDTO mapToUserReadOnlyDTO(User user) {
        return new UserReadOnlyDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    // ===================== MembershipPlan =====================

    /** Από τα δεδομένα του admin σε νέο entity MembershipPlan (ενεργό από προεπιλογή). */
    public MembershipPlan mapToMembershipPlanEntity(MembershipPlanInsertDTO dto) {
        return MembershipPlan.builder()
                .name(dto.name())
                .description(dto.description())
                .durationDays(dto.durationDays())
                .price(dto.price())
                .build();
    }

    /** Από entity MembershipPlan στα στοιχεία που επιστρέφει το API. */
    public MembershipPlanReadOnlyDTO mapToMembershipPlanReadOnlyDTO(MembershipPlan plan) {
        return new MembershipPlanReadOnlyDTO(
                plan.getId(),
                plan.getName(),
                plan.getDescription(),
                plan.getDurationDays(),
                plan.getPrice(),
                plan.getActive()
        );
    }

    // ===================== ClassType =====================

    /** Από τα δεδομένα του admin σε νέο entity ClassType. */
    public ClassType mapToClassTypeEntity(ClassTypeInsertDTO dto) {
        return ClassType.builder()
                .name(dto.name())
                .description(dto.description())
                .durationMinutes(dto.durationMinutes())
                .build();
    }

    /** Από entity ClassType στα στοιχεία που επιστρέφει το API. */
    public ClassTypeReadOnlyDTO mapToClassTypeReadOnlyDTO(ClassType classType) {
        return new ClassTypeReadOnlyDTO(
                classType.getId(),
                classType.getName(),
                classType.getDescription(),
                classType.getDurationMinutes()
        );
    }

    // ===================== Membership =====================

    /**
     * Από entity Membership στα στοιχεία που επιστρέφει το API.
     * Διαβάζει και στοιχεία από τα συνδεδεμένα entities (μέλος, πακέτο) — το Hibernate
     * τα φέρνει από τη βάση εκείνη τη στιγμή (σαν JOIN), επειδή οι σχέσεις είναι LAZY.
     */
    public MembershipReadOnlyDTO mapToMembershipReadOnlyDTO(Membership membership) {
        User member = membership.getMember();
        MembershipPlan plan = membership.getPlan();

        return new MembershipReadOnlyDTO(
                membership.getId(),
                member.getId(),
                member.getFirstName() + " " + member.getLastName(),
                plan.getId(),
                plan.getName(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }

    // ===================== ClassSession =====================

    /**
     * Από entity ClassSession στα στοιχεία που επιστρέφει το API.
     *
     * @param bookedCount πόσες ενεργές κρατήσεις έχει το μάθημα (το μετράει το Service)
     */
    public ClassSessionReadOnlyDTO mapToClassSessionReadOnlyDTO(ClassSession session, long bookedCount) {
        ClassType classType = session.getClassType();
        User trainer = session.getTrainer();

        return new ClassSessionReadOnlyDTO(
                session.getId(),
                classType.getId(),
                classType.getName(),
                trainer.getId(),
                trainer.getFirstName() + " " + trainer.getLastName(),
                session.getStartTime(),
                session.getEndTime(),
                session.getRoom(),
                session.getCapacity(),
                session.getCapacity() - (int) bookedCount
        );
    }

    // ===================== Booking =====================

    /**
     * Από entity Booking στα στοιχεία που επιστρέφει το API.
     * Διαβάζει στοιχεία από δύο επίπεδα σχέσεων: κράτηση → μάθημα → είδος / trainer (σαν δύο JOIN).
     */
    public BookingReadOnlyDTO mapToBookingReadOnlyDTO(Booking booking) {
        User member = booking.getMember();
        ClassSession session = booking.getSession();
        User trainer = session.getTrainer();

        return new BookingReadOnlyDTO(
                booking.getId(),
                member.getId(),
                member.getFirstName() + " " + member.getLastName(),
                session.getId(),
                session.getClassType().getName(),
                trainer.getFirstName() + " " + trainer.getLastName(),
                session.getStartTime(),
                session.getRoom(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}