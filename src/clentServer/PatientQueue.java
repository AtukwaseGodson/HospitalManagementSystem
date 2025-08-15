package clentServer;

import datastructures.*;
import java.util.LinkedList;
import java.util.Queue;

public class PatientQueue {
    private Queue<Patient> waitingList;
    
    public PatientQueue() {
        waitingList = new LinkedList<>();
    }
    
    // Add patient to queue
    public void addPatient(Patient patient) {
        waitingList.offer(patient);
    }
    
    // Remove and return next patient
    public Patient nextPatient() {
        return waitingList.poll();
    }
    
    // Peek at next patient without removing
    public Patient peekNextPatient() {
        return waitingList.peek();
    }
    
    // Get queue size
    public int getWaitingCount() {
        return waitingList.size();
    }
    
    // Check if queue is empty
    public boolean isEmpty() {
        return waitingList.isEmpty();
    }
    
    // Add this new method to get all patients
    public Queue<Patient> getAllPatients() {
        return new LinkedList<>(waitingList); // Return a copy of the queue
    }
}

// Patient class to store patient information
class Patient {
    private int patientId;
    private String firstName;
    private String lastName;
    private String priority; // Can be "Normal" or "Emergency"
    
    public Patient(int patientId, String firstName, String lastName, String priority) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.priority = priority;
    }
    
    // Getters and setters
    public int getPatientId() { return patientId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPriority() { return priority; }
} 