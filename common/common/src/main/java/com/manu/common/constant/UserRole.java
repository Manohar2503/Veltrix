package com.manu.common.constant;

/**
 * User roles across the platform
 */
public enum UserRole {
    ADMIN("ROLE_ADMIN"),
    USER("ROLE_USER"),
    SELLER("ROLE_SELLER"),
    SUPPORT("ROLE_SUPPORT");

    private final String authority;

    UserRole(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }
}
