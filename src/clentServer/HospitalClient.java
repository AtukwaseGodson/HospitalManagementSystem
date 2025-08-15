package clentServer;

import java.io.*;
import java.net.*;
import javax.swing.JOptionPane;

public class HospitalClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 5000;
    
    public HospitalClient() {
        connectToServer();
    }
    
    private void connectToServer() {
        try {
            socket = new Socket(SERVER_IP, SERVER_PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Cannot connect to server: " + e.getMessage());
        }
    }
    
    public HospitalSerializableClass sendRequest(HospitalSerializableClass request) {
        try {
            out.writeObject(request);
            out.flush();
            return (HospitalSerializableClass) in.readObject();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server: " + e.getMessage());
            return null;
        }
    }
    
    public void closeConnection() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
} 