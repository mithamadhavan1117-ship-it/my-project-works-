package com.beautyzone.exception;

/** Thrown for rule violations the user can understand and fix (slot taken, duplicate email, ...). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
