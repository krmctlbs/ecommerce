package com.ecommerce.orderservice.core.service;

import com.ecommerce.orderservice.core.model.Cart;
import com.ecommerce.orderservice.core.model.CartItem;

public interface CartService {

    Cart getCart(String userId);

    Cart addToCart(String userId, CartItem cartItem);

    Cart removeFromCart(String userId, Long productId);

    void clearCart(String userId);
}
