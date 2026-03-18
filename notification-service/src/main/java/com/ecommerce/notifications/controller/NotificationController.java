package com.ecommerce.notifications.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.notifications.dto.NotificationCreateRequest;
import com.ecommerce.notifications.dto.NotificationResponse;
import com.ecommerce.notifications.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getAll() {
        return notificationService.getAll();
    }

    @PostMapping("/internal")
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse createInternal(@Valid @RequestBody NotificationCreateRequest request) {
        return notificationService.create(request);
    }
}
