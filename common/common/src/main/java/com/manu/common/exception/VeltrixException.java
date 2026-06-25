package com.manu.common.exception;

/**
 * Base exception for all Veltrix exceptions.
 * All other exceptions inherit from this.
 */
public class VeltrixException extends RuntimeException {

    private String errorCode;
    private int httpStatus;

    public VeltrixException(String message) {
        super(message);
        this.errorCode = "INTERNAL_ERROR";
        this.httpStatus = 500;
    }

    public VeltrixException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public VeltrixException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "INTERNAL_ERROR";
        this.httpStatus = 500;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
