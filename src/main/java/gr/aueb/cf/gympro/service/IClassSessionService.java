package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.ClassSessionInsertDTO;
import gr.aueb.cf.gympro.dto.ClassSessionReadOnlyDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Οι λειτουργίες που αφορούν το πρόγραμμα μαθημάτων.
 */
public interface IClassSessionService {

    /** Νέο μάθημα στο πρόγραμμα (από τον admin), με έλεγχο επικάλυψης του trainer. */
    ClassSessionReadOnlyDTO createSession(ClassSessionInsertDTO dto);

    ClassSessionReadOnlyDTO getSessionById(Long id);

    /** Το πρόγραμμα: όλα τα μαθήματα που ξεκινούν μέσα σε ένα χρονικό διάστημα. */
    List<ClassSessionReadOnlyDTO> getSchedule(LocalDateTime from, LocalDateTime to);

    /** Όλα τα μαθήματα ενός trainer. */
    List<ClassSessionReadOnlyDTO> getSessionsByTrainer(Long trainerId);
}