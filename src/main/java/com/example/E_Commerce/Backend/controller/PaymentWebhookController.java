package com.example.E_Commerce.Backend.controller;

import com.example.E_Commerce.Backend.service.PaymentService;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/payment")
public class PaymentWebhookController {
    @Autowired
    private PaymentService paymentService;
    private static final String WEBHOOK_SECRET = "your_webhook_secret";



    @PostMapping
    public String handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature
    ) throws Exception {

        boolean isValid = Utils.verifyWebhookSignature(
                payload, signature, WEBHOOK_SECRET
        );

        if (!isValid) {
            throw new RuntimeException("Invalid webhook signature");
        }

        JSONObject json = new JSONObject(payload);
        JSONObject paymentEntity =
                json.getJSONObject("payload")
                        .getJSONObject("payment")
                        .getJSONObject("entity");

        String razorpayOrderId = paymentEntity.getString("order_id");
        String razorpayPaymentId = paymentEntity.getString("id");

        paymentService.verifyAndUpdatePayment(
                razorpayOrderId,
                razorpayPaymentId,
                signature,
                WEBHOOK_SECRET
        );

        return "Webhook processed";
    }

}
