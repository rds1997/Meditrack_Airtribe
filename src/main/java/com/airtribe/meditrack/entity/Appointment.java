package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Appointment — links a Patient to a Doctor at a specific time.
 * Demonstrates: Cloneable deep copy, AppointmentStatus enum.
 */
public class Appointment implements Cloneable, Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private String            appointmentId;
    private Patient           patient;          // nested object — deep copy needed
    private Doctor            doctor;           // nested object
    private LocalDateTime     dateTime;
    private AppointmentStatus status;
    private String            notes;

    public Appointment(String appointmentId, Patient patient, Doctor doctor,
                       LocalDateTime dateTime) {
        this.appointmentId = appointmentId;
        this.patient       = patient;
        this.doctor        = doctor;
        this.dateTime      = dateTime;
        this.status        = AppointmentStatus.PENDING;
        this.notes         = "";
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String            getAppointmentId() { return appointmentId; }
    public Patient           getPatient()        { return patient; }
    public Doctor            getDoctor()         { return doctor; }
    public LocalDateTime     getDateTime()       { return dateTime; }
    public AppointmentStatus getStatus()         { return status; }
    public String            getNotes()          { return notes; }

    public void setStatus(AppointmentStatus status) { this.status = status; }
    public void setNotes(String notes)              { this.notes  = notes; }
    public void setDateTime(LocalDateTime dt)       { this.dateTime = dt; }

    // ── Deep Clone ────────────────────────────────────────────────────────────

    /**
     * Deep clone — clones nested Patient object so mutations don't bleed across.
     * Doctor is treated as value-like (shared reference is acceptable for Doctor).
     */
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.patient = this.patient.clone();   // deep copy the mutable Patient
            // dateTime is immutable — no copy needed
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Should never happen", e);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s  →  Dr. %s | %s | %s",
                appointmentId,
                patient.getName(),
                doctor.getName(),
                dateTime.format(FMT),
                status.getDisplayName());
    }
}
