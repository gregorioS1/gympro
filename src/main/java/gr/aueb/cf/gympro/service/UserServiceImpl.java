package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.core.enums.Role;
import gr.aueb.cf.gympro.core.exceptions.AppObjectAlreadyExistsException;
import gr.aueb.cf.gympro.core.exceptions.AppObjectNotFoundException;
import gr.aueb.cf.gympro.dto.UserInsertDTO;
import gr.aueb.cf.gympro.dto.UserReadOnlyDTO;
import gr.aueb.cf.gympro.mapper.Mapper;
import gr.aueb.cf.gympro.model.User;
import gr.aueb.cf.gympro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Υλοποίηση των λειτουργιών για τους χρήστες.
 * Οι εξαρτήσεις (repository, encoder, mapper) δίνονται από το Spring
 * μέσω του constructor που φτιάχνει το @RequiredArgsConstructor (Dependency Injection).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Mapper mapper;

    @Override
    @Transactional
    public UserReadOnlyDTO registerMember(UserInsertDTO dto) {
        return createUser(dto, Role.MEMBER);
    }

    @Override
    @Transactional
    public UserReadOnlyDTO createTrainer(UserInsertDTO dto) {
        return createUser(dto, Role.TRAINER);
    }

    @Override
    @Transactional(readOnly = true)
    public UserReadOnlyDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(mapper::mapToUserReadOnlyDTO)
                .orElseThrow(() -> new AppObjectNotFoundException("User", "Δεν βρέθηκε χρήστης με id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserReadOnlyDTO> getUsersByRole(Role role) {
        return userRepository.findAllByRole(role)
                .stream()
                .map(mapper::mapToUserReadOnlyDTO)
                .toList();
    }

    /**
     * Κοινή λογική δημιουργίας χρήστη για όλους τους ρόλους.
     * Ελέγχει ότι username και email είναι ελεύθερα, κάνει hash τον κωδικό
     * και ορίζει τον ρόλο που αποφάσισε το Service (όχι ο client).
     */
    private UserReadOnlyDTO createUser(UserInsertDTO dto, Role role) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new AppObjectAlreadyExistsException("User",
                    "Το username " + dto.username() + " χρησιμοποιείται ήδη");
        }
        if (userRepository.existsByEmail(dto.email().toLowerCase())) {
            throw new AppObjectAlreadyExistsException("User",
                    "Το email " + dto.email() + " χρησιμοποιείται ήδη");
        }

        User user = mapper.mapToUserEntity(dto);
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setRole(role);

        User savedUser = userRepository.save(user);
        log.info("Δημιουργήθηκε χρήστης '{}' με ρόλο {}", savedUser.getUsername(), role);

        return mapper.mapToUserReadOnlyDTO(savedUser);
    }
}