package dao;

import exception.AppointmentException;
import model.Appointment;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    /** Checks whether the given doctor already has an active appointment at that date/time. */
    public boolean isDoctorBooked(int doctorId, LocalDate date, LocalTime time) throws SQLException {
        String sql = "SELECT appointment_id FROM appointment WHERE doctor_id=? AND date=? AND time=? AND status <> 'CANCELLED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void bookAppointment(Appointment a) throws AppointmentException, SQLException {
        if (isDoctorBooked(a.getDoctorId(), a.getDate(), a.getTime())) {
            throw new AppointmentException("Doctor " + a.getDoctorId() + " is already booked at "
                    + a.getDate() + " " + a.getTime());
        }
        String sql = "INSERT INTO appointment (appointment_id, patient_id, doctor_id, date, time, status) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getAppointmentId());
            ps.setInt(2, a.getPatientId());
            ps.setInt(3, a.getDoctorId());
            ps.setDate(4, Date.valueOf(a.getDate()));
            ps.setTime(5, Time.valueOf(a.getTime()));
            ps.setString(6, a.getStatus());
            ps.executeUpdate();
        }
    }

    public void updateAppointment(Appointment a) throws AppointmentException, SQLException {
        String sql = "UPDATE appointment SET patient_id=?, doctor_id=?, date=?, time=?, status=? WHERE appointment_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setDate(3, Date.valueOf(a.getDate()));
            ps.setTime(4, Time.valueOf(a.getTime()));
            ps.setString(5, a.getStatus());
            ps.setInt(6, a.getAppointmentId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new AppointmentException("Appointment " + a.getAppointmentId() + " not found for update.");
            }
        }
    }

    public void cancelAppointment(int appointmentId) throws AppointmentException, SQLException {
        String sql = "UPDATE appointment SET status='CANCELLED' WHERE appointment_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new AppointmentException("Appointment " + appointmentId + " not found to cancel.");
            }
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointment";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Appointment> searchByPatientId(int patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointment WHERE patient_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        return new Appointment(
                rs.getInt("appointment_id"),
                rs.getInt("patient_id"),
                rs.getInt("doctor_id"),
                rs.getDate("date").toLocalDate(),
                rs.getTime("time").toLocalTime(),
                rs.getString("status")
        );
    }
}
