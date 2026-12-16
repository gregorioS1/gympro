package gr.aueb.cf.gympro.mapper;

import gr.aueb.cf.gympro.dto.UserInsertDTO;
import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;
import gr.aueb.cf.gympro.model.User;
import org.springframework.stereotype.Component;

/**
 * Μετατροπές ανάμεσα σε entities και DTOs.
 * Συγκεντρώνονται σε ένα σημείο, ώστε να μην επαναλαμβάνονται στα Services.
 */
@Component
public class Mapper {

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
}