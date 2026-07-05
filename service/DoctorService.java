package service;

import dao.DoctorDAO;
import exception.DoctorNotFoundException;
import exception.InvalidAgeException;
import model.Doctor;
import util.Validation;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    public void addDoctor(Doctor d) throws InvalidAgeException, SQLException {
        Validation.validateAge(d.getAge());
        doctorDAO.addDoctor(d);
    }

    public void updateDoctor(Doctor d) throws InvalidAgeException, DoctorNotFoundException, SQLException {
        Validation.validateAge(d.getAge());
        doctorDAO.updateDoctor(d);
    }

    public void deleteDoctor(int id) throws DoctorNotFoundException, SQLException {
        doctorDAO.deleteDoctor(id);
    }

    public Doctor getDoctorById(int id) throws DoctorNotFoundException, SQLException {
        return doctorDAO.getDoctorById(id);
    }

    public List<Doctor> searchByName(String name) throws SQLException {
        return doctorDAO.searchByName(name);
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        return doctorDAO.getAllDoctors();
    }

    /** Doctors sorted by experience (descending) using Comparable. */
    public List<Doctor> getDoctorsByExperience() throws SQLException {
        return doctorDAO.getAllDoctors().stream().sorted().collect(Collectors.toList());
    }

    /** Groups doctors by specialization, sorted alphabetically (TreeMap). */
    public Map<String, List<Doctor>> groupBySpecialization() throws SQLException {
        Map<String, List<Doctor>> map = new TreeMap<>();
        for (Doctor d : doctorDAO.getAllDoctors()) {
            map.computeIfAbsent(d.getSpecialization(), k -> new java.util.ArrayList<>()).add(d);
        }
        return map;
    }

    public long countDoctors() throws SQLException {
        return doctorDAO.getAllDoctors().size();
    }
}
