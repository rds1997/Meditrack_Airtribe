package com.airtribe.meditrack.interfaces;

/**
 * Payable — contract for any entity that can generate and settle a bill.
 */
public interface Payable {

    /**
     * Generate a bill and return the total amount due.
     * @return total amount including taxes
     */
    double generateBill();

    /**
     * Mark payment as settled.
     */
    void pay();

    /**
     * Default method: check whether the entity is fully paid.
     */
    default boolean isPaid() {
        return false; // default; implementors should override with real state
    }
}
