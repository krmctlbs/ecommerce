package com.ecommerce.orderservice.core.service.impl;

import com.ecommerce.orderservice.core.dto.request.CheckoutRequest;
import com.ecommerce.orderservice.core.dto.response.OrderResponse;
import com.ecommerce.orderservice.core.entity.Order;
import com.ecommerce.orderservice.core.entity.OrderItem;
import com.ecommerce.orderservice.core.exception.InvalidOrderException;
import com.ecommerce.orderservice.core.exception.PaymentValidationException;
import com.ecommerce.orderservice.core.model.Cart;
import com.ecommerce.orderservice.core.model.CartItem;
import com.ecommerce.orderservice.core.repository.OrderRepository;
import com.ecommerce.orderservice.core.service.CartService;
import com.ecommerce.orderservice.core.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final RestClient restClient;

    @Value("${services.product-service.url}")
    private String productServiceUrl;

    @Override
    public OrderResponse processCheckout(CheckoutRequest request) {

        Cart cart = cartService.getCart(request.getUserId());
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new InvalidOrderException("Checkout aborted: Your active Redis shopping cart is empty!");
        }

        String cardNumber = request.getCardNumber().replaceAll("\\s+|-", "");
        if (cardNumber.length() < 12 || cardNumber.startsWith("0000")) {
            throw new PaymentValidationException("Mock Payment Authorization Failed! Invalid credit card credentials supplied.");
        }

        List<CartItem> deductedItems = new ArrayList<>();
        try {
            for (CartItem item : cart.getItems()) {
                try {
                    restClient.put()
                            .uri(productServiceUrl + "/api/products/" + item.getProductId() + "/deduct?quantity=" + item.getQuantity())
                            .retrieve()
                            .toBodilessEntity();
                    deductedItems.add(item);
                    log.info("Stock deducted for product ID: {}, quantity: {}", item.getProductId(), item.getQuantity());
                } catch (RestClientResponseException ex) {
                    log.error("Stock deduction failed for product ID: {}. Initiating saga compensation.", item.getProductId());
                    compensateDeductedStock(deductedItems);
                    throw new InvalidOrderException("Checkout aborted: Insufficient inventory stock in Product Service for product ID: " + item.getProductId());
                } catch (Exception ex) {
                    log.error("Communication failure with Product Service for product ID: {}. Initiating saga compensation.", item.getProductId());
                    compensateDeductedStock(deductedItems);
                    throw new InvalidOrderException("Checkout aborted: Unable to communicate with Product Service.");
                }
            }
        } catch (InvalidOrderException ex) {
            throw ex; 
        }

        Order savedOrder;
        try {
            savedOrder = saveOrder(request, cart);
        } catch (Exception ex) {
            log.error("Order persistence failed. Initiating saga compensation for all deducted stock.");
            compensateDeductedStock(deductedItems);
            throw new InvalidOrderException("Checkout aborted: Failed to save order. Stock has been restored.");
        }

        cartService.clearCart(request.getUserId());

        log.info("Checkout completed successfully for user: {}. Order ID: {}", request.getUserId(), savedOrder.getOrderId());
        return OrderResponse.fromEntity(savedOrder);
    }

    private void compensateDeductedStock(List<CartItem> deductedItems) {
        for (CartItem item : deductedItems) {
            try {
                restClient.put()
                        .uri(productServiceUrl + "/api/products/" + item.getProductId() + "/restore?quantity=" + item.getQuantity())
                        .retrieve()
                        .toBodilessEntity();
                log.info("Saga compensation: Restored {} units for product ID: {}", item.getQuantity(), item.getProductId());
            } catch (Exception ex) {
                log.error("CRITICAL: Saga compensation FAILED for product ID: {}. Manual intervention required!", item.getProductId(), ex);
            }
        }
    }

    @Transactional
    protected Order saveOrder(CheckoutRequest request, Cart cart) {
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setTotalAmount(cart.getTotalCartPrice());
        order.setShippingAddress(request.getShippingAddress());
        order.setPaymentStatus("CONFIRMED_MOCK_PAID");
        order.setOrderDate(LocalDateTime.now());

        for (CartItem item : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setUnitPrice(item.getUnitPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setLineTotal(item.getLineTotal());
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        return orderRepository.save(order);
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderException("No finalized order found with ID: " + orderId));
        return OrderResponse.fromEntity(order);
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
