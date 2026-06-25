package com.manu.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Standard API Response wrapper for all endpoints.
 *
 * This ensures consistency across all services.
 *
 * Example response:
 * {
 *   "success": true,
 *   "message": "User created successfully",
 *   "data": { "id": 1, "email": "user@example.com" },
 *   "timestamp": "2026-05-09T10:30:00Z"
 * }
 *
 * Example error response:
 * {
 *   "success": false,
 *   "message": "User already exists",
 *   "error": "USER_ALREADY_EXISTS",
 *   "timestamp": "2026-05-09T10:30:00Z"
 * }
 */
@Data
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String error;

    private Instant timestamp;

    public ApiResponse(boolean success, String message, T data, String error, Instant timestamp) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.error = error;
        this.timestamp = timestamp;
    }

    /**
     * Create a success response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null, Instant.now());
    }

    /**
     * Create a success response without data
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null, null, Instant.now());
    }

    /**
     * Create an error response
     */
    public static <T> ApiResponse<T> error(String message, String error) {
        return new ApiResponse<>(false, message, null, error, Instant.now());
    }
}
