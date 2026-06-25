package com.manu.common.constant;

/**
 * Order statuses throughout their lifecycle
 */
public enum OrderStatus {
    PENDING("Order created, waiting for payment"),
    CONFIRMED("Payment received, order confirmed"),
    PROCESSING("Order is being prepared"),
    SHIPPED("Order has been shipped"),
    DELIVERED("Order delivered"),
    CANCELLED("Order cancelled"),
    FAILED("Order processing failed");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
