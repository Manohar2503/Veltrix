package com.manu.notification_service.service;

import com.manu.notification_service.dto.NotificationRequest;
import com.manu.notification_service.dto.NotificationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class NotificationService {

    private final AtomicLong sequence = new AtomicLong(1);
    private final List<NotificationResponse> store = new ArrayList<>();

    public synchronized NotificationResponse send(NotificationRequest request) {
        NotificationResponse response = NotificationResponse.builder()
                .id(sequence.getAndIncrement())
                .recipient(request.getRecipient())
                .subject(request.getSubject())
                .message(request.getMessage())
                .channel(request.getChannel())
                .status("SENT")
                .sentAt(Instant.now())
                .build();
        store.add(response);
        log.info("Notification sent to {} via {}", request.getRecipient(), request.getChannel());
        return response;
    }

    public synchronized List<NotificationResponse> findAll() {
        return List.copyOf(store);
    }
}
