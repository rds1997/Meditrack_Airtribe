package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * IdGenerator — Singleton (eager initialization) that produces unique IDs.
 *
 * Demonstrates:
 *  - Singleton pattern (eager: instance created at class-load time)
 *  - AtomicInteger for thread-safe counters
 *  - Static initialization block
 */
public final class IdGenerator {

    // ── Eager Singleton ───────────────────────────────────────────────────────
    private static final IdGenerator INSTANCE = new IdGenerator();

    private final AtomicInteger patientCounter;
    private final AtomicInteger doctorCounter;
    private final AtomicInteger appointmentCounter;
    private final AtomicInteger billCounter;

    // Static block — runs once when the class is loaded
    static {
        System.out.println("[IdGenerator] Static init — counter class loaded.");
    }

    private IdGenerator() {
        patientCounter     = new AtomicInteger(1000);
        doctorCounter      = new AtomicInteger(2000);
        appointmentCounter = new AtomicInteger(3000);
        billCounter        = new AtomicInteger(4000);
    }

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public String nextPatientId() {
        return Constants.PATIENT_PREFIX + patientCounter.getAndIncrement();
    }

    public String nextDoctorId() {
        return Constants.DOCTOR_PREFIX + doctorCounter.getAndIncrement();
    }

    public String nextAppointmentId() {
        return Constants.APPOINTMENT_PREFIX + appointmentCounter.getAndIncrement();
    }

    public String nextBillId() {
        return Constants.BILL_PREFIX + billCounter.getAndIncrement();
    }
}
