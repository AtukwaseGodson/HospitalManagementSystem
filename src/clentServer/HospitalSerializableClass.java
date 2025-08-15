package clentServer;

import java.io.Serializable;
import java.util.Date;
import java.time.LocalDateTime;

public class HospitalSerializableClass implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Patient fields
    String patientId, firstName, lastName, gender, phoneNumber, email, address;
    Date dateOfBirth;
    String priority;
    
    // Doctor fields
    String doctorId;
    String specialization;
    String password;
    
    // Prescription fields
    String prescriptionId, medicationId, recordId, dosage, duration;
    
    // Appointment fields
    int appointmentId;
    LocalDateTime appointmentDateTime;
    String appointmentStatus;
    
    // Generic data field for responses
    Object data;
    String errorMessage;
    
    // Patient action flags
    boolean flagSavePatient = false;
    boolean flagFindPatient = false;
    boolean flagDeletePatient = false;
    boolean flagUpdatePatient = false;
    boolean flagViewAllPatients = false;
    
    // Doctor action flags
    boolean flagSignup = false;
    boolean flagUpdateDoctor = false;
    
    // Prescription action flags
    boolean flagSavePrescription = false;
    boolean flagFindPrescription = false;
    boolean flagDeletePrescription = false;
    boolean flagUpdatePrescription = false;
    boolean flagGetMedications = false;
    boolean flagGetRecords = false;
    
    // Appointment action flags
    boolean flagScheduleAppointment = false;
    boolean flagGetDoctorSchedule = false;
    boolean flagCheckTimeSlot = false;
    
    // Response flag
    boolean flagSuccess = false;
    int departmentId;
    boolean flagLogin;
    boolean flagsaveDoctor;
    String shift;
    boolean flagSaveNurse;
    int nurseId;
    boolean flagDeleteNurse;
    boolean flagUpdateNurse;
    String wardName;
    int wardCapacity;
    boolean flagSaveWard;
    String wardId;
    boolean flagUpdateWard;
    boolean flagDeleteWard;
    
    public HospitalSerializableClass() {
        // Initialize all fields to empty/null
        resetFields();
    }
    
    public void resetFields() {
        // Reset all string fields
        patientId = firstName = lastName = gender = "";
        phoneNumber = email = address = priority = "";
        prescriptionId = medicationId = recordId = dosage = duration = "";
        appointmentStatus = "";
        errorMessage = "";
        
        // Reset numeric fields
        appointmentId = 0;
        
        // Reset date fields
        dateOfBirth = null;
        appointmentDateTime = null;
        
        // Reset data
        data = null;
        
        // Reset all flags
        resetFlags();
    }
    
    public void resetFlags() {
        flagSavePatient = flagFindPatient = flagDeletePatient = 
        flagUpdatePatient = flagViewAllPatients = flagSavePrescription = 
        flagFindPrescription = flagDeletePrescription = flagUpdatePrescription = 
        flagGetMedications = flagGetRecords = flagScheduleAppointment = 
        flagGetDoctorSchedule = flagCheckTimeSlot = flagSignup = 
        flagUpdateDoctor = flagSuccess = false;
    }
} 