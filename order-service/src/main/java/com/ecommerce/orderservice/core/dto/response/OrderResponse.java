package com.ecommerce.orderservice.core.dto.response;

import com.ecommerce.orderservice.core.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private String userId;
    private Double totalAmount;
    private String shippingAddress;
    private String paymentStatus;
    private LocalDateTime orderDate;
    private List<OrderItemResponse> items;

    public static OrderResponse fromEntity(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(OrderItemResponse::fromEntity)
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getOrderId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getShippingAddress(),
                order.getPaymentStatus(),
                order.getOrderDate(),
                itemResponses
        );
    }
}
