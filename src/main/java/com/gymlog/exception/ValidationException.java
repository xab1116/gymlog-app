package com.gymlog.exception;

/** Checked exception: input is missing or invalid. The message is shown to the user as is. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
