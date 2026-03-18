package com.ecommerce.orders.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.ecommerce.orders.dto.OrderCreateRequest;
import com.ecommerce.orders.exception.ServiceUnavailableException;
import com.ecommerce.orders.service.impl.OrderServiceImpl;

class OrderFallbackTest {

    @Test
    void fallbackShouldThrowServiceUnavailable() {
        OrderServiceImpl service = new OrderServiceImpl(null, null, "http://product", "http://notification");

        assertThatThrownBy(() -> service.createFallback(new OrderCreateRequest(1L, 2L, 1), new RuntimeException("down")))
                .isInstanceOf(ServiceUnavailableException.class)
                .hasMessageContaining("temporarily unavailable");
    }
}
