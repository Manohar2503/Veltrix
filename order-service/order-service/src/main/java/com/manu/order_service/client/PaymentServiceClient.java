package com.manu.order_service.client;

import com.manu.common.dto.ApiResponse;
import com.manu.order_service.client.dto.PaymentClientResponse;
import com.manu.order_service.client.dto.PaymentProcessClientRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", path = "/api/v1/payments")
public interface PaymentServiceClient {

    @PostMapping("/process")
    ApiResponse<PaymentClientResponse> processPayment(@RequestBody PaymentProcessClientRequest request);
}