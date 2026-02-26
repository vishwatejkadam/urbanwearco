package com.onlineshop.order.service.implementation;

import com.onlineshop.order.model.Cart;
import com.onlineshop.order.model.CartItem;
import com.onlineshop.order.repository.CartRepository;
import com.onlineshop.order.service.CartService;
import com.onlineshop.order.client.ProductClient;
import com.onlineshop.order.client.ProductResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductClient productClient;

    @Override
    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public void addItemToCart(Long userId, Long productId, int quantity, String size) {
        // Check product availability and stock
        ProductResponse product;
        try {
            product = productClient.getProductById(productId);
        } catch (Exception e) {
            System.err.println("Error fetching product from ProductService: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch product details. Please try again.");
        }
        
        if (product == null) {
            System.err.println("Product not found for productId: " + productId);
            throw new RuntimeException("Product not found");
        }
        
        System.out.println("Product stock check - ProductId: " + productId + ", Stock: " + product.getStock() + ", Requested: " + quantity);
        
        if (product.getStock() == null) {
            System.err.println("Product stock is null for productId: " + productId);
            throw new RuntimeException("Product stock information unavailable");
        }
        
        if (product.getStock() <= 0) {
            System.err.println("Product out of stock - ProductId: " + productId + ", Stock: " + product.getStock());
            throw new RuntimeException("Product is out of stock");
        }
        
        if (product.getStock() < quantity) {
            System.err.println("Insufficient stock - ProductId: " + productId + ", Available: " + product.getStock() + ", Requested: " + quantity);
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock() + ", Requested: " + quantity);
        }
        
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) {
            cart = new Cart(userId);
            cart = cartRepository.save(cart);
        }

        List<CartItem> items = cart.getItems();
        CartItem itemToUpdate = null;
        for (CartItem item : items) {
            // Check if same product AND same size exists
            if (item.getProductId().equals(productId) && 
                ((item.getSize() == null && size == null) || 
                 (item.getSize() != null && item.getSize().equals(size)))) {
                itemToUpdate = item;
                break;
            }
        }

        if (itemToUpdate != null) {
            // If item exists with same size, check total quantity doesn't exceed stock
            int newTotalQuantity = itemToUpdate.getQuantity() + quantity;
            if (product.getStock() < newTotalQuantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStock() + ", Requested: " + newTotalQuantity);
            }
            itemToUpdate.setQuantity(newTotalQuantity);
        } else {
            // Else add new item
            CartItem newItem = new CartItem();
            newItem.setProductId(productId);
            newItem.setQuantity(quantity);
            newItem.setSize(size);
            newItem.setCart(cart);
            items.add(newItem);
        }

        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void updateItemQuantity(Long userId, Long productId, int newQuantity) {
        // Check product availability and stock
        ProductResponse product = productClient.getProductById(productId);
        if (product == null) {
            throw new RuntimeException("Product not found");
        }
        if (product.getStock() == null || product.getStock() < newQuantity) {
            throw new RuntimeException("Insufficient stock. Available: " + (product.getStock() != null ? product.getStock() : 0));
        }
        
        Cart cart = cartRepository.findByUserId(userId);
        if (cart != null) {
            for (CartItem item : cart.getItems()) {
                if (item.getProductId().equals(productId)) {
                    // Set exact quantity
                    item.setQuantity(newQuantity);
                    break;
                }
            }
            cartRepository.save(cart);
        }
    }

    @Override
    @Transactional
    public void removeItemFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart != null) {
            Iterator<CartItem> iterator = cart.getItems().iterator();
            while (iterator.hasNext()) {
                CartItem item = iterator.next();
                if (item.getProductId().equals(productId)) {
                    iterator.remove();
                    break;
                }
            }
            cartRepository.save(cart);
        }
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart != null) {
            cart.getItems().clear();
            cartRepository.save(cart);
        }
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart != null) {
            return cart.getItems();
        }
        return new ArrayList<>();
    }
}