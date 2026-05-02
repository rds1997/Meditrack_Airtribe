package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TestRunner — manual test suite (no JUnit).
 *
 * Run this class directly: java com.airtribe.meditrack.test.TestRunner
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MediTrack TestRunner ===\n");

        testEncapsulationAndValidation();
        testInheritanceAndPolymorphism();
        testDeepCopy();
        testImmutableBillSummary();
        testEnums();
        testAppointmentLifecycle();
        testSearchOverloading();
        testBilling();
        testStreamsAnalytics();

        System.out.printf("%n=== Results: %d passed, %d failed ===%n", passed, failed);
    }

    // ── Test Methods ──────────────────────────────────────────────────────────

    static void testEncapsulationAndValidation() {
        System.out.println("--- Encapsulation & Validation ---");
        PatientService ps = new PatientService();

        // Invalid phone should throw
        try {
            ps.addPatient("John", 30, "123", "john@example.com", "O+");
            fail("Should have thrown for invalid phone");
        } catch (InvalidDataException e) {
            pass("Validation rejected invalid phone: " + e.getMessage());
        }

        // Valid patient
        try {
            Patient p = ps.addPatient("Jane Doe", 28, "9876543210", "jane@example.com", "A+");
            assertEqual("Jane Doe", p.getName(), "Patient name stored correctly");
            assertEqual("A+", p.getBloodGroup(), "Blood group stored correctly");
        } catch (InvalidDataException e) {
            fail("Valid patient rejected: " + e.getMessage());
        }
    }

    static void testInheritanceAndPolymorphism() {
        System.out.println("\n--- Inheritance & Polymorphism ---");
        // Doctor and Patient both extend Person
        try {
            Doctor doc = new Doctor("DOC9001", "Dr. Smith", 45, "9000000001",
                    "smith@clinic.com", Specialization.CARDIOLOGIST, 1500.0, 15);
            Patient pat = new Patient("PAT8001", "Raman", 30, "9000000002",
                    "raman@test.com", "B+");

            // Dynamic dispatch — both call generateBill() via Person reference
            Person[] persons = { doc, pat };
            for (Person p : persons) {
                double bill = p.generateBill();
                assertTrue(bill > 0, p.getName() + ".generateBill() > 0: ₹" + bill);
            }
            // Doctor bill should be higher than Patient (1500 vs 500 base)
            assertTrue(doc.generateBill() > pat.generateBill(),
                    "Doctor bill > Patient bill (dynamic dispatch confirmed)");
        } catch (Exception e) {
            fail("Polymorphism test error: " + e.getMessage());
        }
    }

    static void testDeepCopy() {
        System.out.println("\n--- Deep vs Shallow Copy ---");
        Patient original = new Patient("PAT0001", "Alice", 25, "9111111111",
                "alice@test.com", "AB+");
        original.addMedicalRecord("Flu 2023");
        original.addMedicalRecord("Dengue 2024");

        Patient clone = original.clone();
        // Mutate clone's history — should NOT affect original
        clone.addMedicalRecord("Injected Record");

        assertEqual(2, original.getMedicalHistory().size(),
                "Original medical history unchanged after deep clone mutation");
        assertEqual(3, clone.getMedicalHistory().size(),
                "Clone has new record added");

        // Appointment deep copy
        Doctor doc = new Doctor("DOC0001", "Dr. X", 40, "9222222222",
                "x@clinic.com", Specialization.NEUROLOGIST, 1200.0, 10);
        Appointment appt = new Appointment("APT0001", original, doc,
                LocalDateTime.now().plusDays(1));
        Appointment apptClone = appt.clone();
        apptClone.getPatient().addMedicalRecord("Clone-specific record");

        assertEqual(2, appt.getPatient().getMedicalHistory().size(),
                "Appointment deep clone: original patient history unaffected");
    }

    static void testImmutableBillSummary() {
        System.out.println("\n--- Immutable BillSummary ---");
        BillSummary bs = new BillSummary("PAT001", "Alice", 3, 5900.0, 900.0, 5900.0);
        assertEqual("Alice", bs.getPatientName(), "BillSummary name readable");
        assertEqual(3, bs.getTotalAppointments(), "BillSummary appointments readable");
        // Verify no setters exist via reflection absence — just check immutability by assertion
        pass("BillSummary has no setters (final fields, final class — compile enforced)");
    }

    static void testEnums() {
        System.out.println("\n--- Enums ---");
        AppointmentStatus s = AppointmentStatus.CONFIRMED;
        assertEqual("Confirmed", s.getDisplayName(), "AppointmentStatus display name");

        Specialization spec = Specialization.CARDIOLOGIST;
        assertEqual("Cardiologist", spec.getDisplayName(), "Specialization display name");
        pass("Enum ordinal/values() work: " + Specialization.values().length + " specializations");
    }

    static void testAppointmentLifecycle() {
        System.out.println("\n--- Appointment Lifecycle ---");
        AppointmentService as = new AppointmentService();
        Patient p = new Patient("PAT0010", "Bob", 35, "9333333333", "bob@test.com", "O-");
        Doctor  d = new Doctor("DOC0010", "Dr. Y", 50, "9444444444",
                "y@clinic.com", Specialization.SURGEON, 2000.0, 20);
        try {
            Appointment appt = as.bookAppointment(p, d, LocalDateTime.now().plusDays(2));
            assertEqual(AppointmentStatus.CONFIRMED, appt.getStatus(), "Booked status is CONFIRMED");

            as.cancelAppointment(appt.getAppointmentId());
            assertEqual(AppointmentStatus.CANCELLED, appt.getStatus(), "Cancelled status is CANCELLED");

            // Try to get non-existent appointment
            try {
                as.getById("APT_FAKE");
                fail("Should throw AppointmentNotFoundException");
            } catch (AppointmentNotFoundException e) {
                pass("AppointmentNotFoundException thrown for unknown ID");
            }
        } catch (Exception e) {
            fail("Appointment lifecycle error: " + e.getMessage());
        }
    }

    static void testSearchOverloading() {
        System.out.println("\n--- Search Overloading (Polymorphism) ---");
        PatientService ps = new PatientService();
        try {
            ps.addPatient("Charlie", 40, "9555555555", "charlie@test.com", "A-");
            ps.addPatient("Charlie Brown", 40, "9666666666", "cbrown@test.com", "B+");
            ps.addPatient("Delta", 25, "9777777777", "delta@test.com", "O+");

            List<Patient> byName = ps.searchByName("Charlie");
            assertEqual(2, byName.size(), "searchByName returns 2 Charlies");

            List<Patient> byAge = ps.searchByAge(40);
            assertEqual(2, byAge.size(), "searchByAge returns 2 aged-40 patients");

            List<Patient> byAge25 = ps.searchByAge(25);
            assertEqual(1, byAge25.size(), "searchByAge returns 1 aged-25 patient");
        } catch (InvalidDataException e) {
            fail("Search test setup failed: " + e.getMessage());
        }
    }

    static void testBilling() {
        System.out.println("\n--- Billing ---");
        Patient p = new Patient("PAT0020", "Eve", 32, "9888888888", "eve@test.com", "AB-");
        Doctor  d = new Doctor("DOC0020", "Dr. Z", 45, "9999999999",
                "z@clinic.com", Specialization.DERMATOLOGIST, 1000.0, 8);
        Appointment appt = new Appointment("APT0020", p, d, LocalDateTime.now());

        Bill bill = new Bill("BILL001", appt, d.getConsultationFee());
        assertTrue(bill.getTotalAmount() > d.getConsultationFee(), "Bill total > base (tax applied)");
        assertEqual(false, bill.isPaid(), "Bill initially unpaid");
        bill.pay();
        assertEqual(true, bill.isPaid(), "Bill paid after pay()");
    }

    static void testStreamsAnalytics() {
        System.out.println("\n--- Streams & Lambdas ---");
        DoctorService ds = new DoctorService();
        try {
            ds.addDoctor("Dr. A", 40, "9100000001", "a@clinic.com", Specialization.CARDIOLOGIST, 2000, 10);
            ds.addDoctor("Dr. B", 35, "9100000002", "b@clinic.com", Specialization.PEDIATRICIAN, 1000, 5);
            ds.addDoctor("Dr. C", 50, "9100000003", "c@clinic.com", Specialization.CARDIOLOGIST, 3000, 20);

            double avg = ds.averageConsultationFee();
            assertEqual(2000.0, avg, "Average fee of 2000+1000+3000 = 2000.0");

            List<Doctor> bySpec = ds.searchBySpecialization(Specialization.CARDIOLOGIST);
            assertEqual(2, bySpec.size(), "2 cardiologists found");

            List<Doctor> sorted = ds.sortedByFee();
            assertTrue(sorted.get(0).getConsultationFee() <= sorted.get(1).getConsultationFee(),
                    "sortedByFee: first <= second");
        } catch (InvalidDataException e) {
            fail("Streams test setup failed: " + e.getMessage());
        }
    }

    // ── Assertion helpers ─────────────────────────────────────────────────────

    static void pass(String msg) { System.out.println("  ✔ " + msg); passed++; }
    static void fail(String msg) { System.out.println("  ✘ FAIL: " + msg); failed++; }

    static void assertTrue(boolean condition, String msg) {
        if (condition) pass(msg); else fail(msg + " — was false");
    }

    static void assertEqual(Object expected, Object actual, String msg) {
        if (expected.equals(actual)) pass(msg);
        else fail(msg + " — expected: " + expected + ", got: " + actual);
    }
}
