package com.manu.order_service.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentClientResponse {
    private Long id;
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;
    private String status;
    private String transactionRef;
}