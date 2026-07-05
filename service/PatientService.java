package service;

import dao.PatientDAO;
import exception.DuplicatePatientException;
import exception.InvalidAgeException;
import exception.PatientNotFoundException;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.Patient;
import util.Validation;

/**
 * Business logic layer for Patient operations. Validates input before
 * delegating persistence to PatientDAO (MVC / layered architecture).
 */
public class PatientService {

    private final PatientDAO patientDAO = new PatientDAO();

    public void addPatient(Patient p) throws InvalidAgeException, DuplicatePatientException, SQLException {
        Validation.validateAge(p.getAge());
        if (Validation.isEmpty(p.getName())) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        patientDAO.addPatient(p);
    }

    public void updatePatient(Patient p) throws InvalidAgeException, PatientNotFoundException, SQLException {
        Validation.validateAge(p.getAge());
        patientDAO.updatePatient(p);
    }

    public void deletePatient(int id) throws PatientNotFoundException, SQLException {
        patientDAO.deletePatient(id);
    }

    public Patient getPatientById(int id) throws PatientNotFoundException, SQLException {
        return patientDAO.getPatientById(id);
    }

    public List<Patient> searchByName(String name) throws SQLException {
        return patientDAO.searchByName(name);
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientDAO.getAllPatients();
    }

    /** Returns all patients sorted alphabetically by name using Java 8 Streams. */
    public List<Patient> getAllPatientsSorted() throws SQLException {
        return patientDAO.getAllPatients()
                .stream()
                .sorted(Comparator.comparing(Patient::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /** Returns the total number of registered patients (used by the dashboard). */
    public long countPatients() throws SQLException {
        return patientDAO.getAllPatients().size();
    }
}
