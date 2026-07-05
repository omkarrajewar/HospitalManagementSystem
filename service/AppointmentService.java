package service;

import dao.AppointmentDAO;
import exception.AppointmentException;
import model.Appointment;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class AppointmentService {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public void bookAppointment(Appointment a) throws AppointmentException, SQLException {
        appointmentDAO.bookAppointment(a);
    }

    public void updateAppointment(Appointment a) throws AppointmentException, SQLException {
        appointmentDAO.updateAppointment(a);
    }

    public void cancelAppointment(int appointmentId) throws AppointmentException, SQLException {
        appointmentDAO.cancelAppointment(appointmentId);
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        return appointmentDAO.getAllAppointments();
    }

    public List<Appointment> searchByPatientId(int patientId) throws SQLException {
        return appointmentDAO.searchByPatientId(patientId);
    }

    /** Returns only today's appointments (used by the dashboard card). */
    public List<Appointment> getTodaysAppointments() throws SQLException {
        LocalDate today = LocalDate.now();
        return appointmentDAO.getAllAppointments()
                .stream()
                .filter(a -> a.getDate().isEqual(today))
                .collect(Collectors.toList());
    }
}
