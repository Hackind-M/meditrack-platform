package com.meditrack.platform.web;

import com.meditrack.platform.domain.*;
import com.meditrack.platform.service.HospitalSystem;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PageController {

    private final HospitalSystem hospital;
    private final String adminEmail;
    private final String adminPassword;

    public PageController(
            HospitalSystem hospital,
            @Value("${meditrack.admin.email}") String adminEmail,
            @Value("${meditrack.admin.password}") String adminPassword) {
        this.hospital = hospital;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    private boolean isLoggedIn(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("AUTHENTICATED"));
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        return isLoggedIn(session) ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return isLoggedIn(session) ? "redirect:/dashboard" : "login";
    }

    @PostMapping("/login")
    public String handleLogin(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String totp,
            HttpSession session,
            Model model) {
        if (adminEmail.equalsIgnoreCase(email.trim()) && adminPassword.equals(password)) {
            session.setAttribute("AUTHENTICATED", true);
            session.setAttribute("USER_EMAIL", email.trim());
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid email or password.");
        model.addAttribute("email", email);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("patientCount", hospital.getPatientManager().getAllPatients().size());
        model.addAttribute("doctorCount", hospital.getDoctorManager().getAllDoctors().size());
        model.addAttribute("recordCount", hospital.getMedicalRecordManager().getAllRecords().size());
        model.addAttribute("appointmentCount", hospital.getAppointmentManager().getScheduledQueue().size());
        return "dashboard";
    }

    @GetMapping("/patients")
    public String patients(@RequestParam(required = false) String searchId, HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        List<Patient> list = hospital.getPatientManager().getAllPatients();
        if (searchId != null && !searchId.isBlank()) {
            Patient found = hospital.getPatientManager().searchPatient(searchId);
            if (found != null) list = List.of(found);
            else model.addAttribute("error", "Patient " + searchId + " not found.");
        }
        model.addAttribute("patients", list);
        return "patients";
    }

    @PostMapping("/patients")
    public String addPatient(Patient patient, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getPatientManager().registerPatient(patient);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Patient registered: " + patient.getPatientId());
        return "redirect:/patients";
    }

    @GetMapping("/doctors")
    public String doctors(@RequestParam(required = false) String searchId, HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        List<Doctor> list = hospital.getDoctorManager().getAllDoctors();
        if (searchId != null && !searchId.isBlank()) {
            Doctor found = hospital.getDoctorManager().searchDoctor(searchId);
            if (found != null) list = List.of(found);
            else model.addAttribute("error", "Doctor " + searchId + " not found.");
        }
        model.addAttribute("doctors", list);
        return "doctors";
    }

    @PostMapping("/doctors")
    public String addDoctor(Doctor doctor, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getDoctorManager().registerDoctor(doctor);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Doctor registered: " + doctor.getDoctorId());
        return "redirect:/doctors";
    }

    @PostMapping("/doctors/update")
    public String updateDoctor(@RequestParam String existingDoctorId, Doctor updated, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getDoctorManager().updateDoctor(existingDoctorId, updated);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Updated doctor: " + existingDoctorId);
        return "redirect:/doctors";
    }

    @GetMapping("/records")
    public String records(@RequestParam(required = false) String doctorSearchId, HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        model.addAttribute("patients", hospital.getPatientManager().getAllPatients());
        model.addAttribute("doctors", hospital.getDoctorManager().getAllDoctors());
        model.addAttribute("records", hospital.getMedicalRecordManager().getAllRecords());
        if (doctorSearchId != null && !doctorSearchId.isBlank()) {
            Doctor found = hospital.getDoctorManager().searchDoctor(doctorSearchId);
            model.addAttribute("searchedDoctor", found);
            if (found == null) model.addAttribute("error", "Doctor " + doctorSearchId + " not found.");
        }
        return "records";
    }

    @PostMapping("/records")
    public String addRecord(MedicalRecord record, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getMedicalRecordManager().createRecord(record);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Medical record created: " + record.getRecordId());
        return "redirect:/records";
    }

    @GetMapping("/appointments")
    public String appointments(@RequestParam(required = false) String searchId, HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        List<Appointment> list = hospital.getAppointmentManager().getScheduledQueue();
        if (searchId != null && !searchId.isBlank()) {
            Appointment found = hospital.getAppointmentManager().searchAppointment(searchId);
            if (found != null) {
                list = List.of(found);
            } else {
                model.addAttribute("error", "Appointment " + searchId + " not found.");
            }
        }
        model.addAttribute("appointments", list);
        return "appointments";
    }

    @GetMapping("/appointments/check")
    public String checkAvailability(
            @RequestParam String doctorId,
            @RequestParam String date,
            @RequestParam String time,
            HttpSession session,
            RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        boolean available = hospital.getAppointmentManager().checkAvailability(doctorId, date, time);
        if (available) ra.addFlashAttribute("success", "Doctor " + doctorId + " is available on " + date + " at " + time + ".");
        else ra.addFlashAttribute("error", "Doctor " + doctorId + " is NOT available on " + date + " at " + time + ".");
        return "redirect:/appointments";
    }

    @PostMapping("/appointments")
    public String bookAppointment(Appointment appointment, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getAppointmentManager().bookAppointment(appointment);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Appointment booked: " + appointment.getAppointmentId());
        return "redirect:/appointments";
    }

    @PostMapping("/appointments/cancel")
    public String cancelAppointment(@RequestParam String appointmentId, HttpSession session, RedirectAttributes ra) {
        if (!isLoggedIn(session)) return "redirect:/login";
        String err = hospital.getAppointmentManager().cancelAppointment(appointmentId);
        if (err != null) ra.addFlashAttribute("error", err);
        else ra.addFlashAttribute("success", "Cancelled appointment: " + appointmentId);
        return "redirect:/appointments";
    }
}
