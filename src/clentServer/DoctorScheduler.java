package clentServer;

import datastructures.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.TreeMap;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JOptionPane;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class DoctorScheduler {
    private TreeMap<LocalDateTime, Appointment> schedule;
    
    public DoctorScheduler() {
        schedule = new TreeMap<>();
        loadAppointmentsFromDatabase();
    }
    
    private Connection connect() {
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost/hospitalmanagementsystem", "root", "");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection error: " + e.getMessage());
            return null;
        }
    }
    
    private void loadAppointmentsFromDatabase() {
        String query = "SELECT * FROM appointments";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                Appointment appointment = new Appointment(
                    rs.getInt("appointment_id"),
                    rs.getInt("doctor_id"),
                    rs.getInt("patient_id"),
                    rs.getTimestamp("appointment_time").toLocalDateTime(),
                    rs.getString("status")
                );
                schedule.put(appointment.getDateTime(), appointment);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading appointments: " + e.getMessage());
        }
    }
    
    public boolean scheduleAppointment(Appointment appointment) {
        if (!isTimeSlotAvailable(appointment.getDateTime())) {
            return false;
        }
        
        String query = "INSERT INTO appointments (doctor_id, patient_id, appointment_datetime, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, appointment.getDoctorId());
            pst.setInt(2, appointment.getPatientId());
            pst.setObject(3, appointment.getDateTime());
            pst.setString(4, appointment.getStatus());
            
            int result = pst.executeUpdate();
            if (result > 0) {
                schedule.put(appointment.getDateTime(), appointment);
                return true;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error scheduling appointment: " + e.getMessage());
        }
        return false;
    }
    
    public List<Appointment> getDoctorSchedule(int doctorId, LocalDateTime date) {
        List<Appointment> doctorAppointments = new ArrayList<>();
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        String query = "SELECT * FROM appointments WHERE doctor_id = ? AND appointment_datetime BETWEEN ? AND ?";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, doctorId);
            pst.setObject(2, startOfDay);
            pst.setObject(3, endOfDay);
            
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Appointment appointment = new Appointment(
                    rs.getInt("appointment_id"),
                    rs.getInt("doctor_id"),
                    rs.getInt("patient_id"),
                    rs.getTimestamp("appointment_datetime").toLocalDateTime(),
                    rs.getString("status")
                );
                doctorAppointments.add(appointment);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching doctor schedule: " + e.getMessage());
        }
        return doctorAppointments;
    }
    
    private boolean isTimeSlotAvailable(LocalDateTime dateTime) {
        // First check the TreeMap
        if (schedule.containsKey(dateTime)) {
            return false;
        }
        
        // Then check the database to be sure
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_datetime = ?";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, schedule.get(dateTime).getDoctorId());
            pst.setObject(2, dateTime);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0; // Return true if no appointments exist at this time
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error checking time slot availability: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        return true; // If there's an error, assume the slot is available
    }
    
    public boolean isTimeSlotAvailable(int doctorId, LocalDateTime dateTime) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_datetime = ?";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, doctorId);
            pst.setObject(2, dateTime);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0; // Return true if no appointments exist at this time
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error checking time slot availability: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        return true; // If there's an error, assume the slot is available
    }
    
    public void printScheduleToFile() {
        try {
            FileWriter writer = new FileWriter("doctor_schedules.txt");
            PrintWriter printWriter = new PrintWriter(writer);

            printWriter.println("DOCTOR SCHEDULES");
            printWriter.println("================\n");

            if (schedule.isEmpty()) {
                printWriter.println("No schedules found in the system.");
            } else {
                // Group appointments by doctor
                Map<Integer, List<Appointment>> doctorAppointments = new HashMap<>();
                
                // Organize appointments by doctor
                for (Map.Entry<LocalDateTime, Appointment> entry : schedule.entrySet()) {
                    Appointment apt = entry.getValue();
                    doctorAppointments
                        .computeIfAbsent(apt.getDoctorId(), k -> new ArrayList<>())
                        .add(apt);
                }

                // Print each doctor's schedule
                for (Map.Entry<Integer, List<Appointment>> entry : doctorAppointments.entrySet()) {
                    int doctorId = entry.getKey();
                    List<Appointment> appointments = entry.getValue();

                    // Get doctor's name from database
                    String doctorName = getDoctorName(doctorId);
                    printWriter.println("Doctor ID: " + doctorId + " - " + doctorName);
                    printWriter.println("----------------------------------------");

                    // Sort appointments by date/time
                    appointments.sort((a1, a2) -> a1.getDateTime().compareTo(a2.getDateTime()));

                    // Print each appointment
                    for (Appointment apt : appointments) {
                        printWriter.printf("Date/Time: %s\n", 
                            apt.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                        printWriter.printf("Status: %s\n", apt.getStatus());
                        if (apt.getPatientId() > 0) {
                            String patientName = getPatientName(apt.getPatientId());
                            printWriter.printf("Patient: %s (ID: %d)\n", 
                                patientName, apt.getPatientId());
                        }
                        printWriter.println();
                    }
                    printWriter.println();
                }
            }

            printWriter.close();
            writer.close();
            JOptionPane.showMessageDialog(null, 
                "Schedule has been exported to 'doctor_schedules.txt'",
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Error writing to file: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to get doctor's name
    private String getDoctorName(int doctorId) {
        String query = "SELECT first_name, last_name FROM doctors WHERE doctor_id = ?";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, doctorId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getString("first_name") + " " + rs.getString("last_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Doctor";
    }

    // Helper method to get patient's name
    private String getPatientName(int patientId) {
        String query = "SELECT first_name, last_name FROM patients WHERE patient_id = ?";
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, patientId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getString("first_name") + " " + rs.getString("last_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Patient";
    }
}

class Appointment {
    private int appointmentId;
    private int doctorId;
    private int patientId;
    private LocalDateTime dateTime;
    private String status;
    
    public Appointment(int appointmentId, int doctorId, int patientId, LocalDateTime dateTime, String status) {
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.dateTime = dateTime;
        this.status = status;
    }
    
    // Getters and setters
    public int getAppointmentId() { return appointmentId; }
    public int getDoctorId() { return doctorId; }
    public int getPatientId() { return patientId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
} 