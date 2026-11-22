package com.gymlog.exception;

/** Checked exception: a business rule was broken. The message is shown to the user as is. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }
}
