package com.onlineshop.order.controller;

import com.onlineshop.order.dto.CartRequest;
import com.onlineshop.order.model.Cart;
import com.onlineshop.order.model.CartItem;
import com.onlineshop.order.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    private Long getUserIdFromHeader(@RequestHeader("X-User-Id") String userIdHeader) {
        try {
            return Long.parseLong(userIdHeader);
        } catch (NumberFormatException e) {
            return null; // handle invalid or missing header
        }
    }

    @GetMapping
    public ResponseEntity<Cart> getCart(@RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        Cart cart = cartService.getCartByUserId(userId);
        if (cart == null)
            return ResponseEntity.ok(new Cart());  // empty cart
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItem>> getCartItems(@RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        List<CartItem> items = cartService.getCartItems(userId);
        return ResponseEntity.ok(items);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addItemToCart(@RequestHeader("X-User-Id") String userIdHeader,
                                              @RequestBody CartRequest cartRequest) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        try {
            cartService.addItemToCart(userId, cartRequest.getProductId(), cartRequest.getQuantity(), cartRequest.getSize());
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            // Return error message for stock validation failures
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.err.println("Error adding item to cart: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to add item to cart: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateItemQuantity(@RequestHeader("X-User-Id") String userIdHeader,
                                                   @RequestBody CartRequest cartRequest) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        try {
            cartService.updateItemQuantity(userId, cartRequest.getProductId(), cartRequest.getQuantity());
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            // Return error message for stock validation failures
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.err.println("Error updating cart item: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to update cart item: " + e.getMessage());
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<Void> removeItemFromCart(@RequestHeader("X-User-Id") String userIdHeader,
                                                   @RequestParam Long productId) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        cartService.removeItemFromCart(userId, productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(401).build();

        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }
}