package com.ecommerce.orderservice.core.service.impl;

import com.ecommerce.orderservice.core.dto.request.CheckoutRequest;
import com.ecommerce.orderservice.core.exception.InvalidOrderException;
import com.ecommerce.orderservice.core.exception.PaymentValidationException;
import com.ecommerce.orderservice.core.repository.OrderRepository;
import com.ecommerce.orderservice.core.service.CartService;
import com.ecommerce.orderservice.core.model.Cart;
import com.ecommerce.orderservice.core.model.CartItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private CartService cartService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestClient restClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private CheckoutRequest checkoutRequest;

    @BeforeEach
    void setUp() {
        checkoutRequest = new CheckoutRequest();
        checkoutRequest.setUserId("user_123");
        checkoutRequest.setCardNumber("1234567812345678"); 
        checkoutRequest.setCardHolder("John Doe");
        checkoutRequest.setShippingAddress("123 Main St");
    }

    @Test
    @DisplayName("Checkout should fail instantly if the Redis shopping cart is totally empty")
    void processCheckout_EmptyCart_ThrowsInvalidOrderException() {

        Cart emptyCart = new Cart(checkoutRequest.getUserId());
        when(cartService.getCart(checkoutRequest.getUserId())).thenReturn(emptyCart);

        InvalidOrderException exception = assertThrows(InvalidOrderException.class, () -> {
            orderService.processCheckout(checkoutRequest);
        });

        assertEquals("Checkout aborted: Your active Redis shopping cart is empty!", exception.getMessage());
        verify(orderRepository, never()).save(any()); 
    }

    @Test
    @DisplayName("Checkout should fail if the credit card number is invalid (contains zeroes)")
    void processCheckout_InvalidCreditCard_ThrowsPaymentException() {

        Cart validCart = new Cart(checkoutRequest.getUserId());
        validCart.setItems(Collections.singletonList(new CartItem()));
        when(cartService.getCart(checkoutRequest.getUserId())).thenReturn(validCart);

        checkoutRequest.setCardNumber("0000000000000000");

        PaymentValidationException exception = assertThrows(PaymentValidationException.class, () -> {
            orderService.processCheckout(checkoutRequest);
        });

        assertEquals("Mock Payment Authorization Failed! Invalid credit card credentials supplied.", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }
}
