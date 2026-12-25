package com.meditrack.platform.service;

import com.meditrack.platform.domain.Appointment;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AppointmentManager {
    private final List<Appointment> appointments = new ArrayList<>();
    private final PatientManager patientManager;
    private final DoctorManager doctorManager;

    public AppointmentManager(PatientManager patientManager, DoctorManager doctorManager) {
        this.patientManager = patientManager;
        this.doctorManager = doctorManager;
    }

    private boolean isValidAppointmentId(String id) {
        return id != null && id.trim().matches("APP-\\d{4}-\\d{3,}");
    }

    public synchronized boolean checkAvailability(String doctorId, String date, String time) {
        if (doctorId == null || date == null || time == null) return false;
        for (Appointment a : appointments) {
            boolean sameDoctor = a.getDoctorId().equalsIgnoreCase(doctorId.trim());
            boolean sameDate = a.getDate().equalsIgnoreCase(date.trim());
            boolean sameTime = a.getTime().equalsIgnoreCase(time.trim());
            boolean active = !"Cancelled".equalsIgnoreCase(a.getStatus());
            if (sameDoctor && sameDate && sameTime && active) return false;
        }
        return true;
    }

    public synchronized String bookAppointment(Appointment appointment) {
        if (appointment == null) return "Cannot book a null appointment.";
        if (!isValidAppointmentId(appointment.getAppointmentId()))
            return "Invalid Appointment ID format. Expected APP-YYYY-NNN (e.g., APP-2026-001).";
        if (searchAppointment(appointment.getAppointmentId()) != null)
            return "Appointment ID " + appointment.getAppointmentId().trim() + " already exists.";
        if (patientManager.searchPatient(appointment.getPatientId()) == null)
            return "Patient ID " + appointment.getPatientId() + " is not registered.";
        if (doctorManager.searchDoctor(appointment.getDoctorId()) == null)
            return "Doctor ID " + appointment.getDoctorId() + " is not registered.";
        if (!checkAvailability(appointment.getDoctorId(), appointment.getDate(), appointment.getTime()))
            return "Doctor " + appointment.getDoctorId() + " already has a scheduled appointment on " + appointment.getDate() + " at " + appointment.getTime() + ".";
        appointment.setAppointmentId(appointment.getAppointmentId().trim().toUpperCase());
        appointment.setPatientId(appointment.getPatientId().trim().toUpperCase());
        appointment.setDoctorId(appointment.getDoctorId().trim().toUpperCase());
        appointment.setStatus("Scheduled");
        appointments.add(appointment);
        return null;
    }

    public synchronized Appointment searchAppointment(String appointmentId) {
        if (appointmentId == null) return null;
        for (Appointment a : appointments) {
            if (a.getAppointmentId().equalsIgnoreCase(appointmentId.trim())) return a;
        }
        return null;
    }

    public synchronized String cancelAppointment(String appointmentId) {
        Appointment existing = searchAppointment(appointmentId);
        if (existing == null) return "Appointment " + appointmentId + " not found.";
        existing.setStatus("Cancelled");
        return null;
    }

    public synchronized List<Appointment> getScheduledQueue() {
        List<Appointment> copy = new ArrayList<>(appointments);
        copy.sort(Comparator.comparing(a -> (a.getDate() + " " + a.getTime()).toLowerCase()));
        return copy;
    }
}
