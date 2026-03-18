package com.ecommerce.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.notifications.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
