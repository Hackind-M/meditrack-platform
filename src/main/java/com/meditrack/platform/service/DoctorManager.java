package com.meditrack.platform.service;

import com.meditrack.platform.domain.Doctor;
import java.util.ArrayList;
import java.util.List;

public class DoctorManager {
    private final List<Doctor> doctors = new ArrayList<>();

    private boolean isValidDoctorId(String id) {
        return id != null && id.trim().matches("DOC-\\d{3,}");
    }

    public synchronized String registerDoctor(Doctor doctor) {
        if (doctor == null) return "Cannot register a null doctor.";
        if (!isValidDoctorId(doctor.getDoctorId()))
            return "Invalid Doctor ID format. Expected DOC-NNN (e.g., DOC-001).";
        if (searchDoctor(doctor.getDoctorId()) != null)
            return "Doctor ID " + doctor.getDoctorId().trim() + " already exists.";
        doctor.setDoctorId(doctor.getDoctorId().trim().toUpperCase());
        doctors.add(doctor);
        return null;
    }

    public synchronized Doctor searchDoctor(String doctorId) {
        if (doctorId == null) return null;
        for (Doctor d : doctors) {
            if (d.getDoctorId().equalsIgnoreCase(doctorId.trim())) return d;
        }
        return null;
    }

    public synchronized String updateDoctor(String doctorId, Doctor updated) {
        Doctor existing = searchDoctor(doctorId);
        if (existing == null) return "Doctor with ID " + doctorId + " not found.";
        if (updated == null) return "Updated doctor data is missing.";
        existing.setFullName(updated.getFullName());
        existing.setSpecialization(updated.getSpecialization());
        existing.setPhoneNumber(updated.getPhoneNumber());
        return null;
    }

    public synchronized List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }
}
