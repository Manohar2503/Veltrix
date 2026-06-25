package com.manu.common.exception;

/**
 * Thrown when a resource is not found (404)
 */
public class ResourceNotFoundException extends VeltrixException {
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND", 404);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id, "RESOURCE_NOT_FOUND", 404);
    }
}
