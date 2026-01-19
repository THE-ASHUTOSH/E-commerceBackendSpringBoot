package com.example.E_Commerce.Backend.service;


import com.example.E_Commerce.Backend.model.Order;
import com.example.E_Commerce.Backend.model.OrderStatus;
import com.example.E_Commerce.Backend.model.Payment;
import com.example.E_Commerce.Backend.model.PaymentStatus;
import com.example.E_Commerce.Backend.repository.OrderRepository;
import com.example.E_Commerce.Backend.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentService {
    @Autowired
    private RazorpayClient razorpayClient;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PaymentRepository paymentRepository;

    public Payment createRazorpayOrder(String orderId) throws RazorpayException {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Order already paid or invalid");
        }

        JSONObject request = new JSONObject();
        request.put("amount", order.getTotalAmount().intValue() * 100); // paise
        request.put("currency", "INR");
        request.put("receipt", orderId);

        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(request);

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentId(razorpayOrder.get("id"));
        payment.setCreatedAt(Instant.now());

        return paymentRepository.save(payment);
    }

    public void verifyAndUpdatePayment(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature,
            String secret
    ) throws RazorpayException {

        String payload = razorpayOrderId + "|" + razorpayPaymentId;
        boolean isValid = Utils.verifySignature(payload, razorpaySignature, secret);

        Payment payment = paymentRepository.findByPaymentId(razorpayOrderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (isValid) {
            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.PAID);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            order.setStatus(OrderStatus.FAILED);
        }

        paymentRepository.save(payment);
//        payment.setStatus(PaymentStatus.SUCCESS);
        orderRepository.save(order);
    }
}
