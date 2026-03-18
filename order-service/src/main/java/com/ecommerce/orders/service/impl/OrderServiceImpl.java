package com.ecommerce.orders.service.impl;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.ecommerce.orders.dto.NotificationCreateRequest;
import com.ecommerce.orders.dto.OrderCreateRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.dto.ProductAvailabilityResponse;
import com.ecommerce.orders.dto.ProductResponse;
import com.ecommerce.orders.dto.StockUpdateRequest;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderStatus;
import com.ecommerce.orders.exception.BusinessException;
import com.ecommerce.orders.exception.ResourceNotFoundException;
import com.ecommerce.orders.exception.ServiceUnavailableException;
import com.ecommerce.orders.repository.OrderRepository;
import com.ecommerce.orders.service.OrderService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final String productServiceUrl;
    private final String notificationServiceUrl;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            RestTemplate restTemplate,
            @Value("${clients.product-service.url}") String productServiceUrl,
            @Value("${clients.notification-service.url}") String notificationServiceUrl) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
        this.notificationServiceUrl = notificationServiceUrl;
    }

    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "createFallback")
    public OrderResponse create(OrderCreateRequest request) {
        log.info("Creating order userId={} productId={} quantity={}", request.userId(), request.productId(), request.quantity());

        ProductAvailabilityResponse availability = restTemplate.getForObject(
                productServiceUrl + "/api/products/" + request.productId() + "/availability?quantity=" + request.quantity(),
                ProductAvailabilityResponse.class);

        if (availability == null || !availability.available()) {
            throw new BusinessException("Product is not available in requested quantity");
        }

        ProductResponse product = restTemplate.getForObject(
                productServiceUrl + "/api/products/" + request.productId(),
                ProductResponse.class);

        if (product == null) {
            throw new BusinessException("Product details are unavailable");
        }

        int newStock = availability.currentStock() - request.quantity();
        restTemplate.exchange(
                productServiceUrl + "/api/products/" + request.productId() + "/stock",
                HttpMethod.PUT,
                new HttpEntity<>(new StockUpdateRequest(newStock)),
                Void.class);

        Order order = new Order();
        order.setUserId(request.userId());
        order.setProductId(request.productId());
        order.setQuantity(request.quantity());
        order.setTotalPrice(product.price().multiply(java.math.BigDecimal.valueOf(request.quantity())));
        order.setStatus(OrderStatus.NEW);
        order.setCreatedAt(Instant.now());

        Order saved = orderRepository.save(order);

        try {
            restTemplate.postForObject(
                    notificationServiceUrl + "/api/notifications/internal",
                    new NotificationCreateRequest(saved.getId(), saved.getUserId(), "Order created"),
                    Void.class);
        } catch (Exception ex) {
            log.warn("Notification service unavailable for orderId={}", saved.getId());
        }

        return toResponse(saved);
    }

    public OrderResponse createFallback(OrderCreateRequest request, Throwable throwable) {
        log.error("Product service unavailable, fallback activated", throwable);
        throw new ServiceUnavailableException("Order creation is temporarily unavailable: product-service is down");
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getByUserId(Long userId) {
        log.info("Fetching orders for userId={}", userId);
        return orderRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @Override
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        log.info("Updating status for order id={} status={}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order with id=" + id + " not found"));

        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
