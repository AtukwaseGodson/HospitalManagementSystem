package clentServer;

import java.io.*;
import java.net.*;
import java.sql.*;
import javax.swing.JOptionPane;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final HospitalServer server;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    
    public ClientHandler(Socket socket, HospitalServer server) {
        this.clientSocket = socket;
        this.server = server;
    }
    
    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            in = new ObjectInputStream(clientSocket.getInputStream());
            
            while (true) {
                HospitalSerializableClass request = (HospitalSerializableClass) in.readObject();
                handleRequest(request);
            }
        } catch (EOFException e) {
            server.logMessage("Client disconnected");
        } catch (Exception e) {
            server.logMessage("Error handling client: " + e.getMessage());
        } finally {
            closeConnections();
        }
        
    }
    
    private void handleRequest(HospitalSerializableClass request) throws IOException {
        try {
            if (request.flagSignup) {
                handleSignup(request);
            } else if (request.flagLogin) {
                handleLogin(request);
            } else if (request.flagSavePatient) {
                handleSavePatient(request);
            } else if (request.flagFindPatient) {
                handleFindPatient(request);
            } else if (request.flagDeletePatient) {
                handleDeletePatient(request);
            } else if (request.flagUpdatePatient) {
                handleUpdatePatient(request);
            } else if (request.flagViewAllPatients) {
                handleViewAllPatients(request);
            }
            // Add other handlers as needed
            
        } catch (Exception e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
            out.writeObject(request);
        }
    }

    private void handleSavePatient(HospitalSerializableClass request) throws IOException {
        try {
            String query = "INSERT INTO patients (first_name, last_name, gender, phone_number, email, address, date_of_birth, priority) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {
                
                pst.setString(1, request.firstName);
                pst.setString(2, request.lastName);
                pst.setString(3, request.gender);
                pst.setString(4, request.phoneNumber);
                pst.setString(5, request.email);
                pst.setString(6, request.address);
                pst.setDate(7, new java.sql.Date(request.dateOfBirth.getTime()));
                pst.setString(8, request.priority);
                
                int result = pst.executeUpdate();
                request.flagSuccess = (result > 0);
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request);
    }

    private void handleFindPatient(HospitalSerializableClass request) throws IOException {
        try {
            String query = "SELECT * FROM patients WHERE patient_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {
                
                pst.setString(1, request.patientId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    request.firstName = rs.getString("first_name");
                    request.lastName = rs.getString("last_name");
                    request.gender = rs.getString("gender");
                    request.phoneNumber = rs.getString("phone_number");
                    request.email = rs.getString("email");
                    request.address = rs.getString("address");
                    request.dateOfBirth = rs.getDate("date_of_birth");
                    request.priority = rs.getString("priority");
                    request.flagSuccess = true;
                } else {
                    request.flagSuccess = false;
                    request.errorMessage = "Patient not found";
                }
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request);
    }

    private void handleDeletePatient(HospitalSerializableClass request) throws IOException {
        try {
            String query = "DELETE FROM patients WHERE patient_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {
                
                pst.setString(1, request.patientId);
                int result = pst.executeUpdate();
                request.flagSuccess = (result > 0);
                
                if (!request.flagSuccess) {
                    request.errorMessage = "Patient not found or could not be deleted";
                }
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request);
    }

    private void handleUpdatePatient(HospitalSerializableClass request) throws IOException {
        try {
            String query = "UPDATE patients SET first_name=?, last_name=?, gender=?, phone_number=?, email=?, address=?, date_of_birth=?, priority=? WHERE patient_id=?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {
                
                pst.setString(1, request.firstName);
                pst.setString(2, request.lastName);
                pst.setString(3, request.gender);
                pst.setString(4, request.phoneNumber);
                pst.setString(5, request.email);
                pst.setString(6, request.address);
                pst.setDate(7, new java.sql.Date(request.dateOfBirth.getTime()));
                pst.setString(8, request.priority);
                pst.setString(9, request.patientId);
                
                int result = pst.executeUpdate();
                request.flagSuccess = (result > 0);
                
                if (!request.flagSuccess) {
                    request.errorMessage = "Patient not found or could not be updated";
                }
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request);
    }

    private void handleViewAllPatients(HospitalSerializableClass request) throws IOException {
        try {
            String query = "SELECT * FROM patients";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                // Create a list to store all patients
                java.util.List<String[]> patients = new java.util.ArrayList<>();
                
                while (rs.next()) {
                    String[] patient = new String[]{
                        rs.getString("patient_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("gender"),
                        rs.getString("phone_number"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getDate("date_of_birth").toString(),
                        rs.getString("priority")
                    };
                    patients.add(patient);
                }
                
                request.data = patients;
                request.flagSuccess = true;
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request);
    }

    private void handleSignup(HospitalSerializableClass request) throws IOException {
        try {
            String query = "INSERT INTO doctors (first_name, last_name, specialization, phone_number, email, department_id, password) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {

                // Set parameters from the request object
                pst.setString(1, request.firstName);
                pst.setString(2, request.lastName);
                pst.setString(3, request.specialization);
                pst.setString(4, request.phoneNumber);
                pst.setString(5, request.email);
                pst.setInt(6, request.departmentId); // Assuming departmentId is an int
                pst.setString(7, request.password); // Ensure this field exists in HospitalSerializableClass

                int result = pst.executeUpdate();
                request.flagSuccess = (result > 0);
                if (!request.flagSuccess) {
                    request.errorMessage = "Signup failed. Please try again.";
                }
            }
            
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request); // Send the response back to the client
    }

    private void handleLogin(HospitalSerializableClass request) throws IOException {
        try {
            String query = "SELECT * FROM doctors WHERE first_name = ? AND last_name = ? AND password = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query)) {

                // Set parameters from the request object
                pst.setString(1, request.firstName);
                pst.setString(2, request.lastName);
                pst.setString(3, request.password);

                ResultSet rs = pst.executeQuery();
                request.flagSuccess = rs.next(); // If a record is found, login is successful

                if (!request.flagSuccess) {
                    request.errorMessage = "Invalid credentials. Please try again.";
                }
            }
        } catch (SQLException e) {
            request.flagSuccess = false;
            request.errorMessage = e.getMessage();
        }
        out.writeObject(request); // Send the response back to the client
    }
    
    private void closeConnections() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            server.logMessage("Error closing connections: " + e.getMessage());
        }
    }
} 