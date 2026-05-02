package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Patient — extends Person.
 * Demonstrates: inheritance, Cloneable (deep copy), Payable.
 */
public class Patient extends Person implements Cloneable, Serializable {

    private static final long serialVersionUID = 1L;

    private String       bloodGroup;
    private List<String> medicalHistory;  // mutable — requires deep copy
    private boolean      paid;

    public Patient(String id, String name, int age, String phone, String email,
                   String bloodGroup) {
        super(id, name, age, phone, email);
        this.bloodGroup     = bloodGroup;
        this.medicalHistory = new ArrayList<>();
        this.paid           = false;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String       getBloodGroup()     { return bloodGroup; }
    public List<String> getMedicalHistory() { return medicalHistory; }
    public boolean      isPaid()            { return paid; }

    public void setBloodGroup(String bg)    { this.bloodGroup = bg; }
    public void setPaid(boolean paid)       { this.paid = paid; }
    public void addMedicalRecord(String record) { medicalHistory.add(record); }

    /**
     * generateBill — Patient bill is a flat consultation base fee + tax.
     * Overrides Person.generateBill().
     */
    @Override
    public double generateBill() {
        return Constants.CONSULTATION_BASE_FEE * (1 + Constants.TAX_RATE);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%-20s | Blood: %-4s | Age: %-3d | %s",
                getName(), bloodGroup, getAge(), getId());
    }

    // ── Deep Copy via Cloneable ───────────────────────────────────────────────

    /**
     * Deep clone — creates a new Patient with a new copy of medicalHistory list.
     * Shallow clone would share the same list reference — mutations in clone
     * would affect the original. Deep copy prevents that.
     */
    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();
            // Deep copy the mutable List — this is the key difference vs shallow
            copy.medicalHistory = new ArrayList<>(this.medicalHistory);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable is implemented — this should never happen", e);
        }
    }

    @Override
    public String toString() {
        return "Patient{" + super.toString() +
               ", bloodGroup=" + bloodGroup +
               ", history=" + medicalHistory + "}";
    }
}
