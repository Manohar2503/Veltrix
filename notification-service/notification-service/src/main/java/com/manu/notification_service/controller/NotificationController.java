package com.manu.notification_service.controller;

import com.manu.common.dto.ApiResponse;
import com.manu.notification_service.dto.NotificationRequest;
import com.manu.notification_service.dto.NotificationResponse;
import com.manu.notification_service.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Notifications fetched", notificationService.findAll()));
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationResponse>> send(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Notification sent", notificationService.send(request)));
    }
}
