package com.manu.payment_service.controller;

import com.manu.common.dto.ApiResponse;
import com.manu.payment_service.dto.PaymentResponse;
import com.manu.payment_service.dto.ProcessPaymentRequest;
import com.manu.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody ProcessPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed", paymentService.process(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payment fetched", paymentService.findById(id)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> findByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success("Payment fetched", paymentService.findByOrderId(orderId)));
    }
}