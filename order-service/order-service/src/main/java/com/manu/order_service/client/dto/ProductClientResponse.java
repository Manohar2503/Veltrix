package com.manu.order_service.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductClientResponse {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private Boolean active;
}