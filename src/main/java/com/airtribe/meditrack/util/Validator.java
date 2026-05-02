package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

/**
 * Validator — centralized input validation.
 * Demonstrates: static utility methods, custom exception throwing.
 */
public final class Validator {

    private Validator() { /* utility class */ }

    public static void validateName(String name) throws InvalidDataException {
        if (name == null || name.trim().isEmpty())
            throw new InvalidDataException("name", "must not be blank");
        if (name.trim().length() < 2)
            throw new InvalidDataException("name", "must be at least 2 characters");
    }

    public static void validateAge(int age) throws InvalidDataException {
        if (age < 0 || age > 150)
            throw new InvalidDataException("age", "must be between 0 and 150, got: " + age);
    }

    public static void validatePhone(String phone) throws InvalidDataException {
        if (phone == null || !phone.matches("\\d{10}"))
            throw new InvalidDataException("phone", "must be exactly 10 digits, got: " + phone);
    }

    public static void validateEmail(String email) throws InvalidDataException {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[a-z]{2,}$"))
            throw new InvalidDataException("email", "invalid format: " + email);
    }

    public static void validateFee(double fee) throws InvalidDataException {
        if (fee < 0)
            throw new InvalidDataException("consultationFee", "must be non-negative, got: " + fee);
    }

    public static void validateNotNull(Object obj, String fieldName) throws InvalidDataException {
        if (obj == null)
            throw new InvalidDataException(fieldName, "must not be null");
    }
}
