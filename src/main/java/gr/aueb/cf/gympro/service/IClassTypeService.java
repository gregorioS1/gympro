package gr.aueb.cf.gympro.service;

import gr.aueb.cf.gympro.dto.ClassTypeInsertDTO;
import gr.aueb.cf.gympro.dto.ClassTypeReadOnlyDTO;

import java.util.List;

/**
 * Οι λειτουργίες που αφορούν τα είδη μαθημάτων.
 */
public interface IClassTypeService {

    ClassTypeReadOnlyDTO createClassType(ClassTypeInsertDTO dto);

    ClassTypeReadOnlyDTO updateClassType(Long id, ClassTypeInsertDTO dto);

    /** Διαγραφή, μόνο αν το είδος δεν χρησιμοποιείται σε κανένα μάθημα του προγράμματος. */
    void deleteClassType(Long id);

    ClassTypeReadOnlyDTO getClassTypeById(Long id);

    List<ClassTypeReadOnlyDTO> getAllClassTypes();
}