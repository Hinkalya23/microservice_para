package com.ecommerce.orders.service;

import java.util.List;

import com.ecommerce.orders.dto.OrderCreateRequest;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.entity.OrderStatus;

public interface OrderService {

    OrderResponse create(OrderCreateRequest request);

    List<OrderResponse> getByUserId(Long userId);

    OrderResponse updateStatus(Long id, OrderStatus status);
}
