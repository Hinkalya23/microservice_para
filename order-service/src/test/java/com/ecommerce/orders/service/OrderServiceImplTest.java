package com.ecommerce.orders.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.ecommerce.orders.dto.OrderCreateRequest;
import com.ecommerce.orders.dto.ProductAvailabilityResponse;
import com.ecommerce.orders.dto.ProductResponse;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderStatus;
import com.ecommerce.orders.exception.BusinessException;
import com.ecommerce.orders.exception.ResourceNotFoundException;
import com.ecommerce.orders.repository.OrderRepository;
import com.ecommerce.orders.service.impl.OrderServiceImpl;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, restTemplate, "http://product", "http://notification");
    }

    @Test
    void shouldCreateOrder() {
        when(restTemplate.getForObject(eq("http://product/api/products/2/availability?quantity=1"), eq(ProductAvailabilityResponse.class)))
                .thenReturn(new ProductAvailabilityResponse(2L, true, 10));
        when(restTemplate.getForObject(eq("http://product/api/products/2"), eq(ProductResponse.class)))
                .thenReturn(new ProductResponse(2L, "Phone", "desc", BigDecimal.valueOf(100), 10));
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.PUT), any(), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            o.setCreatedAt(Instant.now());
            return o;
        });
        when(restTemplate.postForObject(any(String.class), any(), eq(Void.class))).thenReturn(null);

        var response = orderService.create(new OrderCreateRequest(1L, 2L, 1));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(OrderStatus.NEW);
    }

    @Test
    void shouldThrowBusinessExceptionWhenProductUnavailable() {
        when(restTemplate.getForObject(eq("http://product/api/products/2/availability?quantity=2"), eq(ProductAvailabilityResponse.class)))
                .thenReturn(new ProductAvailabilityResponse(2L, false, 1));

        assertThatThrownBy(() -> orderService.create(new OrderCreateRequest(1L, 2L, 2)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldGetOrdersByUserId() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(7L);
        order.setProductId(2L);
        order.setQuantity(1);
        order.setTotalPrice(BigDecimal.TEN);
        order.setStatus(OrderStatus.NEW);
        order.setCreatedAt(Instant.now());

        when(orderRepository.findByUserId(7L)).thenReturn(List.of(order));

        var result = orderService.getByUserId(7L);

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldUpdateStatus() {
        Order order = new Order();
        order.setId(11L);
        order.setUserId(1L);
        order.setProductId(2L);
        order.setQuantity(1);
        order.setTotalPrice(BigDecimal.TEN);
        order.setStatus(OrderStatus.NEW);
        order.setCreatedAt(Instant.now());

        when(orderRepository.findById(11L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.updateStatus(11L, OrderStatus.PAID);

        assertThat(response.status()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingUnknownOrder() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateStatus(999L, OrderStatus.CANCELLED))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
