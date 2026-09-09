package com.ecommerce.orderservice.core.service.impl;

import com.ecommerce.orderservice.core.model.Cart;
import com.ecommerce.orderservice.core.model.CartItem;
import com.ecommerce.orderservice.core.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CART_PREFIX = "cart:";

    private String getCartKey(String userId) {
        return CART_PREFIX + userId;
    }

    @Override
    public Cart getCart(String userId) {
        String key = getCartKey(userId);
        Object existing = redisTemplate.opsForValue().get(key);
        if (existing instanceof Cart cart) {
            return cart;
        }
        return new Cart(userId);
    }

    @Override
    public Cart addToCart(String userId, CartItem newItem) {
        Cart cart = getCart(userId);

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(newItem.getProductId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + newItem.getQuantity());
            if (newItem.getUnitPrice() != null) {
                existingItem.setUnitPrice(newItem.getUnitPrice());
            }
        } else {
            cart.getItems().add(newItem);
        }

        cart.recalculateTotal();
        redisTemplate.opsForValue().set(getCartKey(userId), cart);
        return cart;
    }

    @Override
    public Cart removeFromCart(String userId, Long productId) {
        Cart cart = getCart(userId);
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cart.recalculateTotal();
        redisTemplate.opsForValue().set(getCartKey(userId), cart);
        return cart;
    }

    @Override
    public void clearCart(String userId) {
        redisTemplate.delete(getCartKey(userId));
    }
}
