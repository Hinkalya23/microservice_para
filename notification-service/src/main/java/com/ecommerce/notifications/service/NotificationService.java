package com.ecommerce.notifications.service;

import java.util.List;

import com.ecommerce.notifications.dto.NotificationCreateRequest;
import com.ecommerce.notifications.dto.NotificationResponse;

public interface NotificationService {

    NotificationResponse create(NotificationCreateRequest request);

    List<NotificationResponse> getAll();
}
