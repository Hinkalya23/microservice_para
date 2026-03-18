package com.ecommerce.notifications.service.impl;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.notifications.dto.NotificationCreateRequest;
import com.ecommerce.notifications.dto.NotificationResponse;
import com.ecommerce.notifications.entity.Notification;
import com.ecommerce.notifications.repository.NotificationRepository;
import com.ecommerce.notifications.service.NotificationService;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public NotificationResponse create(NotificationCreateRequest request) {
        log.info("Logging notification for orderId={} userId={}", request.orderId(), request.userId());

        Notification notification = new Notification();
        notification.setOrderId(request.orderId());
        notification.setUserId(request.userId());
        notification.setMessage(request.message());
        notification.setCreatedAt(Instant.now());

        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAll() {
        return notificationRepository.findAll().stream().map(this::toResponse).toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getOrderId(),
                notification.getUserId(),
                notification.getMessage(),
                notification.getCreatedAt());
    }
}
