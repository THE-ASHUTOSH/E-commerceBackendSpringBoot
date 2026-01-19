package com.example.E_Commerce.Backend.controller;

import com.example.E_Commerce.Backend.model.Payment;
import com.example.E_Commerce.Backend.service.PaymentService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public Payment createPayment(@RequestParam String orderId) throws RazorpayException {
        return paymentService.createRazorpayOrder(orderId);
    }

}
