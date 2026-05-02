package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.List;
import java.util.stream.Collectors;

/**
 * PatientService — CRUD and search for Patient entities.
 *
 * Demonstrates: Searchable interface (overloading searchByX methods).
 */
public class PatientService implements Searchable<Patient> {

    private final DataStore<Patient> store = new DataStore<>();

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public Patient addPatient(String name, int age, String phone, String email,
                              String bloodGroup) throws InvalidDataException {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);

        String id = IdGenerator.getInstance().nextPatientId();
        Patient p = new Patient(id, name, age, phone, email, bloodGroup);
        store.put(id, p);
        System.out.println("[PatientService] Added: " + p.getDisplayInfo());
        return p;
    }

    public boolean updatePatient(String id, String phone, String email)
            throws InvalidDataException {
        Patient p = store.get(id);
        if (p == null) return false;
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        p.setPhone(phone);
        p.setEmail(email);
        return true;
    }

    public boolean removePatient(String id) {
        return store.remove(id) != null;
    }

    public List<Patient> getAllPatients() {
        return store.getAll();
    }

    public void loadPatients(List<Patient> patients) {
        patients.forEach(p -> store.put(p.getId(), p));
    }

    // ── Searchable (overloaded) ───────────────────────────────────────────────

    @Override
    public Patient searchById(String id) {
        return store.get(id);
    }

    @Override
    public List<Patient> searchByName(String name) {
        String lower = name.toLowerCase();
        return store.getAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /** searchByAge — overloaded search, default in interface but fully implemented here. */
    @Override
    public List<Patient> searchByAge(int age) {
        return store.getAll().stream()
                .filter(p -> p.getAge() == age)
                .collect(Collectors.toList());
    }

    /** Search by blood group. */
    public List<Patient> searchByBloodGroup(String bloodGroup) {
        return store.getAll().stream()
                .filter(p -> p.getBloodGroup().equalsIgnoreCase(bloodGroup))
                .collect(Collectors.toList());
    }
}
