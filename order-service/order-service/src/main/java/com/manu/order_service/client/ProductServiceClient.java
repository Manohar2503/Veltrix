package com.manu.order_service.client;

import com.manu.common.dto.ApiResponse;
import com.manu.order_service.client.dto.AdjustStockClientRequest;
import com.manu.order_service.client.dto.ProductClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "product-service", path = "/api/v1/products")
public interface ProductServiceClient {

    @GetMapping("/{id}")
    ApiResponse<ProductClientResponse> getProductById(@PathVariable("id") Long id);

    @PostMapping("/{id}/stock")
    ApiResponse<ProductClientResponse> adjustStock(@PathVariable("id") Long id,
                                                   @RequestBody AdjustStockClientRequest request);
}