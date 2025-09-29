package com.ey.service;

import java.util.List;

import com.ey.dto.OrderCreateRequest;
import com.ey.dto.OrderResponse;

public interface OrderService {
    OrderResponse placeOrder(OrderCreateRequest orderRequest);
    OrderResponse getOrderById(Long orderId);
    List<OrderResponse> getOrdersByUserId();
    List<OrderResponse> getAllOrders();
}
