package com.meditrack.platform.service;

import com.meditrack.platform.domain.MedicalRecord;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordManager {
    private final List<MedicalRecord> records = new ArrayList<>();
    private final PatientManager patientManager;
    private final DoctorManager doctorManager;

    public MedicalRecordManager(PatientManager patientManager, DoctorManager doctorManager) {
        this.patientManager = patientManager;
        this.doctorManager = doctorManager;
    }

    private boolean isValidRecordId(String id) {
        return id != null && id.trim().matches("MR-\\d{4}-[A-Za-z]{2,}-\\d{3,}");
    }

    public synchronized String createRecord(MedicalRecord record) {
        if (record == null) return "Cannot create a null medical record.";
        if (!isValidRecordId(record.getRecordId()))
            return "Invalid Record ID format. Expected MR-YYYY-DIAG-NNN (e.g., MR-2026-CAR-001).";
        if (searchRecord(record.getRecordId()) != null)
            return "Medical record ID " + record.getRecordId().trim() + " already exists.";
        if (patientManager.searchPatient(record.getPatientId()) == null)
            return "Patient ID " + record.getPatientId() + " is not registered.";
        if (doctorManager.searchDoctor(record.getDoctorId()) == null)
            return "Doctor ID " + record.getDoctorId() + " is not registered.";
        record.setRecordId(record.getRecordId().trim().toUpperCase());
        record.setPatientId(record.getPatientId().trim().toUpperCase());
        record.setDoctorId(record.getDoctorId().trim().toUpperCase());
        records.add(record);
        return null;
    }

    public synchronized MedicalRecord searchRecord(String recordId) {
        if (recordId == null) return null;
        for (MedicalRecord r : records) {
            if (r.getRecordId().equalsIgnoreCase(recordId.trim())) return r;
        }
        return null;
    }

    public synchronized List<MedicalRecord> getAllRecords() {
        return new ArrayList<>(records);
    }
}
