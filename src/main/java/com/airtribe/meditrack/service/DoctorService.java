package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DoctorService — CRUD and search operations for Doctor entities.
 *
 * Demonstrates: Searchable polymorphism (overloading), streams + lambdas (Bonus D).
 */
public class DoctorService implements Searchable<Doctor> {

    private final DataStore<Doctor> store = new DataStore<>();

    // ── CRUD ─────────────────────────────────────────────────────────────────

    /**
     * Add a new doctor after validation.
     */
    public Doctor addDoctor(String name, int age, String phone, String email,
                            Specialization spec, double fee, int experience)
            throws InvalidDataException {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        Validator.validateFee(fee);

        String id = IdGenerator.getInstance().nextDoctorId();
        Doctor doc = new Doctor(id, name, age, phone, email, spec, fee, experience);
        store.put(id, doc);
        System.out.println("[DoctorService] Added: " + doc.getDisplayInfo());
        return doc;
    }

    /** Update an existing doctor's mutable fields. */
    public boolean updateDoctor(String id, String phone, String email,
                                double fee, int experience) throws InvalidDataException {
        Doctor doc = store.get(id);
        if (doc == null) return false;
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        Validator.validateFee(fee);
        doc.setPhone(phone);
        doc.setEmail(email);
        doc.setConsultationFee(fee);
        doc.setExperienceYears(experience);
        return true;
    }

    /** Remove a doctor by ID. */
    public boolean removeDoctor(String id) {
        return store.remove(id) != null;
    }

    public List<Doctor> getAllDoctors() {
        return store.getAll();
    }

    public void loadDoctors(List<Doctor> doctors) {
        doctors.forEach(d -> store.put(d.getId(), d));
    }

    // ── Searchable — overloaded searchByX (polymorphism) ─────────────────────

    @Override
    public Doctor searchById(String id) {
        return store.get(id);
    }

    @Override
    public List<Doctor> searchByName(String name) {
        String lower = name.toLowerCase();
        return store.getAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /** Search by specialization — overload on type, demonstrates polymorphism. */
    public List<Doctor> searchBySpecialization(Specialization spec) {
        return store.getAll().stream()
                .filter(d -> d.getSpecialization() == spec)
                .collect(Collectors.toList());
    }

    // ── Streams analytics (Bonus D) ───────────────────────────────────────────

    /** Average consultation fee across all doctors. */
    public double averageConsultationFee() {
        return store.getAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

    /** Doctors sorted by consultation fee ascending. */
    public List<Doctor> sortedByFee() {
        return store.getSorted(Comparator.comparingDouble(Doctor::getConsultationFee));
    }
}
