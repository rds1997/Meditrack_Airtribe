package com.airtribe.meditrack.constants;

/**
 * Application-wide constants for MediTrack.
 * Uses a static initializer block to simulate config loading.
 */
public final class Constants {

    // Tax and billing
    public static final double TAX_RATE;
    public static final double CONSULTATION_BASE_FEE;

    // File paths
    public static final String PATIENTS_FILE    = "data/patients.csv";
    public static final String DOCTORS_FILE     = "data/doctors.csv";
    public static final String APPOINTMENTS_FILE = "data/appointments.csv";
    public static final String SERIAL_FILE      = "data/meditrack.ser";

    // ID prefixes
    public static final String PATIENT_PREFIX     = "PAT";
    public static final String DOCTOR_PREFIX      = "DOC";
    public static final String APPOINTMENT_PREFIX = "APT";
    public static final String BILL_PREFIX        = "BILL";

    // Static initializer — simulates loading config from environment/file
    static {
        System.out.println("[Config] Loading application constants...");
        TAX_RATE            = 0.18;   // 18% GST
        CONSULTATION_BASE_FEE = 500.0;
        System.out.println("[Config] TAX_RATE=" + TAX_RATE + ", BASE_FEE=" + CONSULTATION_BASE_FEE);
    }

    private Constants() { /* prevent instantiation */ }
}
