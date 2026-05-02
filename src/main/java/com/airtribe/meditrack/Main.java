package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main — entry point for MediTrack.
 *
 * Supports optional --loadData flag to seed from CSV files.
 * Demonstrates: menu-driven UI, command-line args, full application flow.
 */
public class Main {

    private static final DoctorService      doctorService      = new DoctorService();
    private static final PatientService     patientService     = new PatientService();
    private static final AppointmentService appointmentService = new AppointmentService();
    private static final Scanner            sc                 = new Scanner(System.in);

    public static void main(String[] args) {
        // Constants static block fires on first reference
        System.out.println("=== MediTrack v1.0 ===");
        System.out.printf("Tax Rate: %.0f%%  |  Base Fee: ₹%.0f%n",
                Constants.TAX_RATE * 100, Constants.CONSULTATION_BASE_FEE);

        // Handle --loadData command-line argument (Bonus A)
        for (String arg : args) {
            if ("--loadData".equalsIgnoreCase(arg)) {
                loadData();
                break;
            }
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Choice: ");
            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> doctorMenu();
                case 3 -> appointmentMenu();
                case 4 -> billingMenu();
                case 5 -> analyticsMenu();
                case 6 -> saveData();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    // ── Menus ─────────────────────────────────────────────────────────────────

    static void printMainMenu() {
        System.out.println("\n╔══════════════════════════╗");
        System.out.println("║    MEDITRACK — MAIN MENU ║");
        System.out.println("╠══════════════════════════╣");
        System.out.println("║ 1. Patient Management    ║");
        System.out.println("║ 2. Doctor Management     ║");
        System.out.println("║ 3. Appointments          ║");
        System.out.println("║ 4. Billing               ║");
        System.out.println("║ 5. Analytics             ║");
        System.out.println("║ 6. Save Data (CSV)       ║");
        System.out.println("║ 0. Exit                  ║");
        System.out.println("╚══════════════════════════╝");
    }

    static void patientMenu() {
        System.out.println("\n--- Patient Management ---");
        System.out.println("1. Add Patient   2. View All   3. Search   4. Remove");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> addPatient();
            case 2 -> listPatients();
            case 3 -> searchPatient();
            case 4 -> removePatient();
        }
    }

    static void doctorMenu() {
        System.out.println("\n--- Doctor Management ---");
        System.out.println("1. Add Doctor   2. View All   3. Search by Name   4. Search by Specialization");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> addDoctor();
            case 2 -> listDoctors();
            case 3 -> { String n = readLine("Name: "); doctorService.searchByName(n).forEach(System.out::println); }
            case 4 -> searchDoctorBySpec();
        }
    }

    static void appointmentMenu() {
        System.out.println("\n--- Appointments ---");
        System.out.println("1. Book   2. View All   3. View by Patient   4. Cancel   5. Complete");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> bookAppointment();
            case 2 -> appointmentService.getAllAppointments().forEach(System.out::println);
            case 3 -> { String pid = readLine("Patient ID: "); appointmentService.getByPatient(pid).forEach(System.out::println); }
            case 4 -> cancelAppointment();
            case 5 -> completeAppointment();
        }
    }

    static void billingMenu() {
        System.out.println("\n--- Billing ---");
        System.out.println("1. Generate Bill for Appointment   2. Patient Bill Summary");
        int c = readInt("Choice: ");
        if (c == 1) generateBill();
        else if (c == 2) billSummary();
    }

    static void analyticsMenu() {
        System.out.println("\n--- Analytics (Streams) ---");
        System.out.println("1. Avg Doctor Fee   2. Appointments per Doctor   3. Doctors sorted by Fee");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> System.out.printf("Average consultation fee: ₹%.2f%n", doctorService.averageConsultationFee());
            case 2 -> {
                Map<String, Long> counts = appointmentService.appointmentsPerDoctor();
                counts.forEach((name, cnt) -> System.out.printf("  Dr. %-20s → %d appointment(s)%n", name, cnt));
            }
            case 3 -> doctorService.sortedByFee().forEach(d ->
                    System.out.printf("  Dr. %-20s ₹%.0f%n", d.getName(), d.getConsultationFee()));
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    static void addPatient() {
        try {
            String name  = readLine("Name: ");
            int    age   = readInt("Age: ");
            String phone = readLine("Phone (10 digits): ");
            String email = readLine("Email: ");
            String bg    = readLine("Blood Group: ");
            Patient p = patientService.addPatient(name, age, phone, email, bg);
            System.out.println("Added: " + p.getDisplayInfo());
        } catch (InvalidDataException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    static void listPatients() {
        List<Patient> all = patientService.getAllPatients();
        if (all.isEmpty()) { System.out.println("No patients registered."); return; }
        all.forEach(p -> System.out.println("  " + p.getDisplayInfo()));
    }

    static void searchPatient() {
        System.out.println("Search by: 1. ID   2. Name   3. Age");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> {
                Patient p = patientService.searchById(readLine("ID: "));
                System.out.println(p != null ? p : "Not found.");
            }
            case 2 -> patientService.searchByName(readLine("Name: ")).forEach(System.out::println);
            case 3 -> patientService.searchByAge(readInt("Age: ")).forEach(System.out::println);
        }
    }

    static void removePatient() {
        String id = readLine("Patient ID to remove: ");
        System.out.println(patientService.removePatient(id) ? "Removed." : "Not found.");
    }

    static void addDoctor() {
        try {
            String name  = readLine("Name: ");
            int    age   = readInt("Age: ");
            String phone = readLine("Phone: ");
            String email = readLine("Email: ");
            System.out.println("Specializations: ");
            Specialization[] specs = Specialization.values();
            for (int i = 0; i < specs.length; i++)
                System.out.printf("  %d. %s%n", i + 1, specs[i].getDisplayName());
            int si = readInt("Choose: ") - 1;
            Specialization spec = (si >= 0 && si < specs.length) ? specs[si] : Specialization.GENERAL_PHYSICIAN;
            double fee = Double.parseDouble(readLine("Consultation Fee: "));
            int exp    = readInt("Experience (years): ");
            Doctor d = doctorService.addDoctor(name, age, phone, email, spec, fee, exp);
            System.out.println("Added: " + d.getDisplayInfo());
        } catch (InvalidDataException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void listDoctors() {
        List<Doctor> all = doctorService.getAllDoctors();
        if (all.isEmpty()) { System.out.println("No doctors registered."); return; }
        all.forEach(d -> System.out.println("  " + d.getDisplayInfo()));
    }

    static void searchDoctorBySpec() {
        Specialization[] specs = Specialization.values();
        for (int i = 0; i < specs.length; i++)
            System.out.printf("  %d. %s%n", i + 1, specs[i].getDisplayName());
        int si = readInt("Choose specialization: ") - 1;
        if (si < 0 || si >= specs.length) { System.out.println("Invalid."); return; }
        doctorService.searchBySpecialization(specs[si]).forEach(d -> System.out.println("  " + d.getDisplayInfo()));
    }

    static void bookAppointment() {
        try {
            String pid = readLine("Patient ID: ");
            Patient p = patientService.searchById(pid);
            if (p == null) { System.out.println("Patient not found."); return; }
            String did = readLine("Doctor ID: ");
            Doctor d = doctorService.searchById(did);
            if (d == null) { System.out.println("Doctor not found."); return; }
            String dtStr = readLine("Date & Time (dd-MM-yyyy HH:mm): ");
            LocalDateTime dt = DateUtil.parse(dtStr);
            appointmentService.bookAppointment(p, d, dt);
        } catch (InvalidDataException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void cancelAppointment() {
        String id = readLine("Appointment ID to cancel: ");
        try { appointmentService.cancelAppointment(id); }
        catch (AppointmentNotFoundException e) { System.out.println(e.getMessage()); }
    }

    static void completeAppointment() {
        String id = readLine("Appointment ID to complete: ");
        try { appointmentService.completeAppointment(id); System.out.println("Marked complete."); }
        catch (AppointmentNotFoundException e) { System.out.println(e.getMessage()); }
    }

    static void generateBill() {
        String aid = readLine("Appointment ID: ");
        try {
            Appointment appt = appointmentService.getById(aid);
            String billId = IdGenerator.getInstance().nextBillId();
            double base = appt.getDoctor().getConsultationFee();
            Bill bill = new Bill(billId, appt, base);
            System.out.println(bill);
            System.out.println("\nPay now? (y/n): ");
            if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
                bill.pay();
                appt.getPatient().setPaid(true);
            }
        } catch (AppointmentNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    static void billSummary() {
        String pid = readLine("Patient ID: ");
        Patient p = patientService.searchById(pid);
        if (p == null) { System.out.println("Patient not found."); return; }
        List<Appointment> appts = appointmentService.getByPatient(pid);
        double totalBilled = appts.stream()
                .mapToDouble(a -> a.getDoctor().getConsultationFee() * (1 + Constants.TAX_RATE))
                .sum();
        double totalTax = appts.stream()
                .mapToDouble(a -> a.getDoctor().getConsultationFee() * Constants.TAX_RATE)
                .sum();
        BillSummary summary = new BillSummary(pid, p.getName(), appts.size(),
                totalBilled, totalTax, p.isPaid() ? totalBilled : 0.0);
        System.out.println(summary);
    }

    // ── File I/O ──────────────────────────────────────────────────────────────

    static void saveData() {
        CSVUtil.savePatients(patientService.getAllPatients(), Constants.PATIENTS_FILE);
        CSVUtil.saveDoctors(doctorService.getAllDoctors(), Constants.DOCTORS_FILE);
        System.out.println("Data saved to " + Constants.PATIENTS_FILE + " and " + Constants.DOCTORS_FILE);
    }

    static void loadData() {
        doctorService.loadDoctors(CSVUtil.loadDoctors(Constants.DOCTORS_FILE));
        patientService.loadPatients(CSVUtil.loadPatients(Constants.PATIENTS_FILE));
        System.out.println("Data loaded from CSV files.");
    }

    // ── Input helpers ─────────────────────────────────────────────────────────

    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        System.out.print(prompt);
        try { int v = Integer.parseInt(sc.nextLine().trim()); return v; }
        catch (NumberFormatException e) { return -1; }
    }
}
