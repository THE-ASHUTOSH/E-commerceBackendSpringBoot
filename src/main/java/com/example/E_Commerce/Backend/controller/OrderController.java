package com.example.E_Commerce.Backend.controller;

import com.example.E_Commerce.Backend.dto.CreateOrderRequest;
import com.example.E_Commerce.Backend.model.Order;
import com.example.E_Commerce.Backend.model.OrderItem;
import com.example.E_Commerce.Backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @PostMapping
    public Map<String, Object> createOrder(@RequestBody CreateOrderRequest request) {

        Order order = orderService.createOrderFromCart(request.getUserId());
        List<OrderItem> items = orderService.getOrderItems(order.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("userId", order.getUserId());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("items", items);

        return response;
    }
    @GetMapping("/{orderId}")
    public Map<String, Object> getOrder(@PathVariable String orderId) {

        Order order = orderService.getOrderById(orderId);
        List<OrderItem> items = orderService.getOrderItems(orderId);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("userId", order.getUserId());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("items", items);

        return response;
    }
}
