package com.airtribe.meditrack.exception;

/**
 * InvalidDataException — thrown when input data fails validation.
 * Demonstrates: custom exception, field-level context.
 */
public class InvalidDataException extends Exception {

    private final String fieldName;

    public InvalidDataException(String fieldName, String message) {
        super("Invalid value for '" + fieldName + "': " + message);
        this.fieldName = fieldName;
    }

    public InvalidDataException(String fieldName, String message, Throwable cause) {
        super("Invalid value for '" + fieldName + "': " + message, cause);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
