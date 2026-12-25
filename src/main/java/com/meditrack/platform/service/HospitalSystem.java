package com.meditrack.platform.service;

import com.meditrack.platform.domain.*;
import org.springframework.stereotype.Service;

@Service
public class HospitalSystem {
    private final PatientManager patientManager = new PatientManager();
    private final DoctorManager doctorManager = new DoctorManager();
    private final MedicalRecordManager medicalRecordManager;
    private final AppointmentManager appointmentManager;

    public HospitalSystem() {
        this.medicalRecordManager = new MedicalRecordManager(patientManager, doctorManager);
        this.appointmentManager = new AppointmentManager(patientManager, doctorManager);

        patientManager.registerPatient(new Patient("TG-2026-001", "Abebe Bikila", 34, "Male", "+251-911-000111"));
        doctorManager.registerDoctor(new Doctor("DOC-001", "Dr. Hanna Tadesse", "Cardiology", "+251-911-222333"));
        medicalRecordManager.createRecord(new MedicalRecord("MR-2026-CAR-001", "TG-2026-001", "DOC-001", "Routine checkup", "Continue exercise", "2026-12-25"));
        appointmentManager.bookAppointment(new Appointment("APP-2026-001", "TG-2026-001", "DOC-001", "2026-12-26", "09:30", "Scheduled"));
    }

    public PatientManager getPatientManager() { return patientManager; }
    public DoctorManager getDoctorManager() { return doctorManager; }
    public MedicalRecordManager getMedicalRecordManager() { return medicalRecordManager; }
    public AppointmentManager getAppointmentManager() { return appointmentManager; }
}
