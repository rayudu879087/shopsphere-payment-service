package com.shopsphere.payment;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "shopsphere.kafka.enabled", havingValue = "false", matchIfMissing = true)
class LocalPaymentEvents implements PaymentEvents {
    @Override
    public void publish(Payment payment) {
    }
}
