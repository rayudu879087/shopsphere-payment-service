package com.shopsphere.payment;

import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PaymentController {
    private final PaymentRepository payments;
    private final PaymentEvents events;

    PaymentController(PaymentRepository payments, PaymentEvents events) {
        this.payments = payments;
        this.events = events;
    }

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "healthy", "service", "payment-service");
    }

    @PostMapping("/api/v1/payments/create-order")
    @ResponseStatus(HttpStatus.CREATED)
    Payment create(@RequestBody Map<String, String> body) {
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setOrderId(body.get("orderId"));
        payment.setStatus("CREATED");
        payments.save(payment);
        events.publish(payment);
        return payment;
    }

    @PostMapping("/api/v1/payments/verify")
    Payment verify(@RequestBody Map<String, String> body) {
        Payment payment = payments.findById(body.get("paymentId")).orElseThrow();
        payment.setStatus("CAPTURED");
        payments.save(payment);
        events.publish(payment);
        return payment;
    }
}
