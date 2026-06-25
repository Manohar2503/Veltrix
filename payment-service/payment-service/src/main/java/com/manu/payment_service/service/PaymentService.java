package com.manu.payment_service.service;

import com.manu.common.exception.BadRequestException;
import com.manu.common.exception.ResourceNotFoundException;
import com.manu.payment_service.dto.PaymentResponse;
import com.manu.payment_service.dto.ProcessPaymentRequest;
import com.manu.payment_service.entity.Payment;
import com.manu.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public PaymentResponse findById(Long id) {
        return toResponse(paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id)));
    }

    @Transactional(readOnly = true)
    public PaymentResponse findByOrderId(Long orderId) {
        return toResponse(paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order", orderId)));
    }

    public PaymentResponse process(ProcessPaymentRequest request) {
        if (request.getAmount().signum() <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero");
        }

        return paymentRepository.findByOrderId(request.getOrderId())
                .map(this::toResponse)
                .orElseGet(() -> {
                    Payment payment = Payment.builder()
                            .orderId(request.getOrderId())
                            .userId(request.getUserId())
                            .amount(request.getAmount())
                            .paymentMethod(request.getPaymentMethod())
                            .status("SUCCESS")
                            .transactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                            .build();
                    return toResponse(paymentRepository.save(payment));
                });
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .transactionRef(payment.getTransactionRef())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}