package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Bill — generated for an Appointment.
 * Demonstrates: Payable interface, tax computation.
 */
public class Bill implements Payable, Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private String        billId;
    private Appointment   appointment;
    private double        baseAmount;
    private double        taxAmount;
    private double        totalAmount;
    private boolean       paid;
    private LocalDateTime generatedAt;

    public Bill(String billId, Appointment appointment, double baseAmount) {
        this.billId      = billId;
        this.appointment = appointment;
        this.baseAmount  = baseAmount;
        this.taxAmount   = baseAmount * Constants.TAX_RATE;
        this.totalAmount = baseAmount + taxAmount;
        this.paid        = false;
        this.generatedAt = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String      getBillId()     { return billId;      }
    public double      getBaseAmount() { return baseAmount;  }
    public double      getTaxAmount()  { return taxAmount;   }
    public double      getTotalAmount(){ return totalAmount; }
    public Appointment getAppointment(){ return appointment; }

    // ── Payable implementation ────────────────────────────────────────────────

    @Override
    public double generateBill() {
        return totalAmount;
    }

    @Override
    public void pay() {
        this.paid = true;
        System.out.println("✔ Payment of ₹" + String.format("%.2f", totalAmount) +
                           " received for Bill " + billId);
    }

    @Override
    public boolean isPaid() {
        return paid;
    }

    @Override
    public String toString() {
        return String.format(
            "┌─ Bill ID    : %s%n" +
            "│  Patient    : %s%n" +
            "│  Doctor     : Dr. %s%n" +
            "│  Base Amt   : ₹%.2f%n" +
            "│  Tax (18%%)  : ₹%.2f%n" +
            "│  Total      : ₹%.2f%n" +
            "│  Status     : %s%n" +
            "└─ Generated  : %s",
            billId,
            appointment.getPatient().getName(),
            appointment.getDoctor().getName(),
            baseAmount, taxAmount, totalAmount,
            paid ? "PAID" : "UNPAID",
            generatedAt.format(FMT));
    }
}
