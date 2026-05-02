package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CSVUtil — CSV read/write for Patients, Doctors, Appointments.
 *
 * Demonstrates: File I/O (Bonus A), try-with-resources, String.split(",").
 */
public final class CSVUtil {

    private CSVUtil() {}

    // ── Patients ──────────────────────────────────────────────────────────────

    public static void savePatients(List<Patient> patients, String filePath) {
        ensureDir(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("id,name,age,phone,email,bloodGroup");
            bw.newLine();
            for (Patient p : patients) {
                bw.write(String.join(",",
                        p.getId(), escape(p.getName()), String.valueOf(p.getAge()),
                        p.getPhone(), p.getEmail(), p.getBloodGroup()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error saving patients: " + e.getMessage());
        }
    }

    public static List<Patient> loadPatients(String filePath) {
        List<Patient> list = new ArrayList<>();
        File f = new File(filePath);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;
                Patient pat = new Patient(p[0], p[1], Integer.parseInt(p[2].trim()),
                        p[3], p[4], p[5]);
                list.add(pat);
            }
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error loading patients: " + e.getMessage());
        }
        return list;
    }

    // ── Doctors ───────────────────────────────────────────────────────────────

    public static void saveDoctors(List<Doctor> doctors, String filePath) {
        ensureDir(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("id,name,age,phone,email,specialization,fee,experience");
            bw.newLine();
            for (Doctor d : doctors) {
                bw.write(String.join(",",
                        d.getId(), escape(d.getName()), String.valueOf(d.getAge()),
                        d.getPhone(), d.getEmail(),
                        d.getSpecialization().name(),
                        String.valueOf(d.getConsultationFee()),
                        String.valueOf(d.getExperienceYears())));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error saving doctors: " + e.getMessage());
        }
    }

    public static List<Doctor> loadDoctors(String filePath) {
        List<Doctor> list = new ArrayList<>();
        File f = new File(filePath);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 8) continue;
                Doctor doc = new Doctor(p[0], p[1], Integer.parseInt(p[2].trim()),
                        p[3], p[4],
                        Specialization.valueOf(p[5].trim()),
                        Double.parseDouble(p[6].trim()),
                        Integer.parseInt(p[7].trim()));
                list.add(doc);
            }
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error loading doctors: " + e.getMessage());
        }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static void ensureDir(String filePath) {
        File dir = new File(filePath).getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace(",", ";");
    }
}
