package com.ordermangementsystem.order.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PaymentService {

    /**
     * Step 2: Process the payment for the given order.
     *
     * In a real system this would call a payment gateway (Stripe, PayPal, etc.).
     * Here we simulate a successful charge and log the activity.
     *
     * @param orderId    the order being paid for
     * @param amount     the amount to charge
     * @param customerId the customer being charged
     */
    public void processPayment(Long orderId, Double amount, Long customerId) {
        log.info("=== STEP 2: Processing payment for order {} ===", orderId);
        log.info("  Charging customer {} an amount of ${} for order {}", customerId, amount, orderId);

        // Simulate payment gateway processing time
        simulateProcessing(300);

        log.info("  Payment of ${} successfully charged for order {}", amount, orderId);
    }

    private void simulateProcessing(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
