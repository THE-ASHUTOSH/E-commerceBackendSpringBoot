package com.example.E_Commerce.Backend.service;

import com.example.E_Commerce.Backend.dto.AddToCartRequest;
import com.example.E_Commerce.Backend.model.CartItem;
import com.example.E_Commerce.Backend.model.Product;
import com.example.E_Commerce.Backend.repository.CartItemRepository;
import com.example.E_Commerce.Backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private ProductRepository productRepository;

    public CartItem addToCart(AddToCartRequest request) {

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(request.getUserId(), request.getProductId())
                .orElse(null);

        int requestedQty = request.getQuantity();

        if (cartItem != null) {
            int updatedQty = cartItem.getQuantity() + requestedQty;

            if (updatedQty > product.getStock()) {
                throw new RuntimeException("Insufficient stock available");
            }

            cartItem.setQuantity(updatedQty);
            return cartItemRepository.save(cartItem);
        }

        if (requestedQty > product.getStock()) {
            throw new RuntimeException("Insufficient stock available");
        }

        CartItem newItem = new CartItem();
        newItem.setUserId(request.getUserId());
        newItem.setProductId(request.getProductId());
        newItem.setQuantity(requestedQty);

        return cartItemRepository.save(newItem);
    }
    public List<CartItem> getUserCart(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }

}
