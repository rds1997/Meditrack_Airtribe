package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;

import java.io.Serializable;

/**
 * Doctor — extends Person.
 * Demonstrates: inheritance, super(), constructor chaining, method overriding.
 */
public class Doctor extends Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private double         consultationFee;
    private int            experienceYears;

    // ── Static counter — incremented via static block in IdGenerator ──────────

    /**
     * Full constructor — calls super() for Person fields.
     */
    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee, int experienceYears) {
        super(id, name, age, phone, email);
        this.specialization  = specialization;
        this.consultationFee = consultationFee;
        this.experienceYears = experienceYears;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Specialization getSpecialization()           { return specialization;  }
    public double         getConsultationFee()          { return consultationFee; }
    public int            getExperienceYears()          { return experienceYears; }
    public void setSpecialization(Specialization s)     { this.specialization = s; }
    public void setConsultationFee(double fee)          { this.consultationFee = fee; }
    public void setExperienceYears(int years)           { this.experienceYears = years; }

    /**
     * generateBill — for a Doctor, the bill is the consultation fee + tax.
     * Overrides Person.generateBill() — demonstrates polymorphism.
     */
    @Override
    public double generateBill() {
        return consultationFee * (1 + Constants.TAX_RATE);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("Dr. %-20s | %-22s | Fee: ₹%-8.0f | Exp: %d yrs | %s",
                getName(), specialization.getDisplayName(), consultationFee,
                experienceYears, getId());
    }

    @Override
    public String toString() {
        return "Doctor{" + super.toString() +
               ", spec=" + specialization +
               ", fee=" + consultationFee +
               ", exp=" + experienceYears + "}";
    }
}
