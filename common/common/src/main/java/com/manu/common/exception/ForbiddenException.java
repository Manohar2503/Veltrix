package com.manu.common.exception;

/**
 * Thrown when a caller is authenticated but not allowed to access a resource (403)
 */
public class ForbiddenException extends VeltrixException {
    public ForbiddenException(String message) {
        super(message, "FORBIDDEN", 403);
    }
}
