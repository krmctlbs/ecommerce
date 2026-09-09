package com.ecommerce.orderservice.core.service;

import com.ecommerce.orderservice.core.dto.request.CheckoutRequest;
import com.ecommerce.orderservice.core.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse processCheckout(CheckoutRequest checkoutRequest);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getOrdersByUserId(String userId);
}
