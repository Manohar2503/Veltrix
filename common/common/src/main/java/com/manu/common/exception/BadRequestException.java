package com.manu.common.exception;

/**
 * Thrown when request validation fails or business logic is violated (400)
 */
public class BadRequestException extends VeltrixException {
    public BadRequestException(String message) {
        super(message, "BAD_REQUEST", 400);
    }
}
