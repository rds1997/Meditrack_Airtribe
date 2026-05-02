package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AppointmentService — manages appointment lifecycle.
 *
 * Demonstrates: AppointmentStatus enum, exception handling, streams (Bonus D).
 */
public class AppointmentService {

    private final DataStore<Appointment> store = new DataStore<>();

    // ── Create ────────────────────────────────────────────────────────────────

    public Appointment bookAppointment(Patient patient, Doctor doctor,
                                       LocalDateTime dateTime) throws InvalidDataException {
        Validator.validateNotNull(patient, "patient");
        Validator.validateNotNull(doctor, "doctor");
        Validator.validateNotNull(dateTime, "dateTime");

        String id = IdGenerator.getInstance().nextAppointmentId();
        Appointment appt = new Appointment(id, patient, doctor, dateTime);
        appt.setStatus(AppointmentStatus.CONFIRMED);
        store.put(id, appt);

        System.out.println("[AppointmentService] Booked: " + appt);
        return appt;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    public Appointment getById(String id) throws AppointmentNotFoundException {
        Appointment a = store.get(id);
        if (a == null) throw new AppointmentNotFoundException(id);
        return a;
    }

    public List<Appointment> getAllAppointments() {
        return store.getAll();
    }

    public List<Appointment> getByPatient(String patientId) {
        return store.getAll().stream()
                .filter(a -> a.getPatient().getId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Appointment> getByDoctor(String doctorId) {
        return store.getAll().stream()
                .filter(a -> a.getDoctor().getId().equals(doctorId))
                .collect(Collectors.toList());
    }

    // ── Cancel ────────────────────────────────────────────────────────────────

    public void cancelAppointment(String id) throws AppointmentNotFoundException {
        Appointment a = getById(id);
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            System.out.println("Appointment " + id + " is already cancelled.");
            return;
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        System.out.println("[AppointmentService] Cancelled: " + id);
    }

    public void completeAppointment(String id) throws AppointmentNotFoundException {
        Appointment a = getById(id);
        a.setStatus(AppointmentStatus.COMPLETED);
    }

    // ── Streams analytics (Bonus D) ───────────────────────────────────────────

    /** Count appointments per doctor. */
    public Map<String, Long> appointmentsPerDoctor() {
        return store.getAll().stream()
                .collect(Collectors.groupingBy(
                        a -> a.getDoctor().getName(),
                        Collectors.counting()));
    }

    /** Appointments for a specific status. */
    public List<Appointment> getByStatus(AppointmentStatus status) {
        return store.getAll().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }
}
