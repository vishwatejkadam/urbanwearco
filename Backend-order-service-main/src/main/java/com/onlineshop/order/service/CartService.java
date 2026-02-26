package com.onlineshop.order.service;

import com.onlineshop.order.model.Cart;
import com.onlineshop.order.model.CartItem;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public interface CartService {
    Cart getCartByUserId(Long userId);

    void addItemToCart(Long userId, Long productId, int quantity, String size);

    void updateItemQuantity(Long userId, Long productId, int quantity);

    void removeItemFromCart(Long userId, Long productId);

    void clearCart(Long userId);

    List<CartItem> getCartItems(Long userId);
}