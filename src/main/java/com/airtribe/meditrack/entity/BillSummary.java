package com.airtribe.meditrack.entity;

/**
 * BillSummary — immutable snapshot of billing data.
 *
 * Immutability rules:
 *  1. Class is final — cannot be subclassed.
 *  2. All fields are private and final — set only in constructor.
 *  3. No setters.
 *  4. No mutable object references exposed (all primitives/String here).
 *  5. Thread-safe by construction.
 */
public final class BillSummary {

    private final String patientId;
    private final String patientName;
    private final int    totalAppointments;
    private final double totalBilled;
    private final double totalTax;
    private final double totalPaid;

    public BillSummary(String patientId, String patientName,
                       int totalAppointments,
                       double totalBilled, double totalTax, double totalPaid) {
        this.patientId          = patientId;
        this.patientName        = patientName;
        this.totalAppointments  = totalAppointments;
        this.totalBilled        = totalBilled;
        this.totalTax           = totalTax;
        this.totalPaid          = totalPaid;
    }

    // Only getters — no setters
    public String getPatientId()         { return patientId;         }
    public String getPatientName()       { return patientName;       }
    public int    getTotalAppointments() { return totalAppointments; }
    public double getTotalBilled()       { return totalBilled;       }
    public double getTotalTax()          { return totalTax;          }
    public double getTotalPaid()         { return totalPaid;         }

    @Override
    public String toString() {
        return String.format("BillSummary[%s | %s | appts=%d | billed=₹%.2f | tax=₹%.2f | paid=₹%.2f]",
                patientId, patientName, totalAppointments, totalBilled, totalTax, totalPaid);
    }
}
