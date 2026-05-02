package com.airtribe.meditrack.exception;

/**
 * AppointmentNotFoundException — thrown when an appointment ID cannot be found.
 * Demonstrates: custom checked exception, exception chaining.
 */
public class AppointmentNotFoundException extends Exception {

    private final String appointmentId;

    public AppointmentNotFoundException(String appointmentId) {
        super("Appointment not found: " + appointmentId);
        this.appointmentId = appointmentId;
    }

    public AppointmentNotFoundException(String appointmentId, Throwable cause) {
        super("Appointment not found: " + appointmentId, cause);
        this.appointmentId = appointmentId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }
}
