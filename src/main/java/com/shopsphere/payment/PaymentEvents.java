package com.shopsphere.payment;

public interface PaymentEvents {
    void publish(Payment payment);
}
