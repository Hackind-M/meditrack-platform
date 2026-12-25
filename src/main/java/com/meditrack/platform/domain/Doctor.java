package com.meditrack.platform.domain;

public class Doctor {
    private String doctorId;
    private String fullName;
    private String specialization;
    private String phoneNumber;

    public Doctor() {}

    public Doctor(String doctorId, String fullName, String specialization, String phoneNumber) {
        this.doctorId = doctorId;
        this.fullName = fullName;
        this.specialization = specialization;
        this.phoneNumber = phoneNumber;
    }

    public String getDoctorId() { return doctorId; }
    public String getFullName() { return fullName; }
    public String getSpecialization() { return specialization; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
