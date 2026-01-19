package com.example.E_Commerce.Backend.service;

import com.example.E_Commerce.Backend.model.*;
import com.example.E_Commerce.Backend.repository.CartItemRepository;
import com.example.E_Commerce.Backend.repository.OrderItemRepository;
import com.example.E_Commerce.Backend.repository.OrderRepository;
import com.example.E_Commerce.Backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class OrderService {
    @Autowired
    private  OrderRepository orderRepository;
    @Autowired
    private  OrderItemRepository orderItemRepository;
    @Autowired
    private  CartItemRepository cartItemRepository;
    @Autowired
    private  ProductRepository productRepository;

    public Order createOrderFromCart(String userId) {

        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalAmount = 0.0;

        // Validate stock & calculate total
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (item.getQuantity() > product.getStock()) {
                throw new RuntimeException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            totalAmount += item.getQuantity() * product.getPrice();
        }
        // Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());

        Order savedOrder = orderRepository.save(order);

        // Create order items & reduce stock
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId()).get();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(savedOrder.getId());
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItemRepository.save(orderItem);

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        // Clear cart
        cartItemRepository.deleteByUserId(userId);

        return savedOrder;
    }

    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<OrderItem> getOrderItems(String orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }


}
