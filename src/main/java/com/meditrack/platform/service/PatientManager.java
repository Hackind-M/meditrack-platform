package com.meditrack.platform.service;

import com.meditrack.platform.domain.Patient;
import java.util.ArrayList;
import java.util.List;

public class PatientManager {
    private final List<Patient> patients = new ArrayList<>();

    private boolean isValidPatientId(String id) {
        return id != null && id.trim().matches("TG-\\d{4}-\\d{3,}");
    }

    public synchronized String registerPatient(Patient patient) {
        if (patient == null) return "Cannot register a null patient.";
        if (!isValidPatientId(patient.getPatientId()))
            return "Invalid Patient ID format. Expected TG-YYYY-NNN (e.g., TG-2026-001).";
        if (searchPatient(patient.getPatientId()) != null)
            return "Patient ID " + patient.getPatientId().trim() + " already exists.";
        patient.setPatientId(patient.getPatientId().trim().toUpperCase());
        patients.add(patient);
        return null;
    }

    public synchronized Patient searchPatient(String patientId) {
        if (patientId == null) return null;
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId.trim())) return p;
        }
        return null;
    }

    public synchronized String updatePatient(String patientId, Patient updated) {
        Patient existing = searchPatient(patientId);
        if (existing == null) return "Patient with ID " + patientId + " not found.";
        if (updated == null) return "Updated patient data is missing.";
        existing.setFullName(updated.getFullName());
        existing.setAge(updated.getAge());
        existing.setGender(updated.getGender());
        existing.setPhoneNumber(updated.getPhoneNumber());
        return null;
    }

    public synchronized List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }
}
