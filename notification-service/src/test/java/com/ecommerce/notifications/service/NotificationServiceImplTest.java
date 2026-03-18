package com.ecommerce.notifications.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.notifications.dto.NotificationCreateRequest;
import com.ecommerce.notifications.entity.Notification;
import com.ecommerce.notifications.repository.NotificationRepository;
import com.ecommerce.notifications.service.impl.NotificationServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository repository;

    private NotificationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new NotificationServiceImpl(repository);
    }

    @Test
    void shouldCreateNotification() {
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            n.setId(1L);
            n.setCreatedAt(Instant.now());
            return n;
        });

        var result = service.create(new NotificationCreateRequest(1L, 2L, "created"));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.message()).isEqualTo("created");
    }

    @Test
    void shouldGetAllNotifications() {
        Notification n = new Notification();
        n.setId(1L);
        n.setOrderId(1L);
        n.setUserId(2L);
        n.setMessage("created");
        n.setCreatedAt(Instant.now());
        when(repository.findAll()).thenReturn(List.of(n));

        var result = service.getAll();

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldReturnEmptyListWhenNoNotifications() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        var result = service.getAll();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldKeepOrderAndUserIds() {
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            n.setId(11L);
            n.setCreatedAt(Instant.now());
            return n;
        });

        var result = service.create(new NotificationCreateRequest(55L, 77L, "message"));

        assertThat(result.orderId()).isEqualTo(55L);
        assertThat(result.userId()).isEqualTo(77L);
    }

    @Test
    void shouldSetTimestampOnCreate() {
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            n.setId(11L);
            n.setCreatedAt(Instant.now());
            return n;
        });

        var result = service.create(new NotificationCreateRequest(1L, 2L, "message"));

        assertThat(result.createdAt()).isNotNull();
    }
}
