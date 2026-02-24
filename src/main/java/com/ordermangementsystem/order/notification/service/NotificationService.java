package com.ordermangementsystem.order.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    /**
     * Step 6: Notify the customer that their order was processed successfully.
     *
     * In a real system this would send an email, push notification, or SMS.
     * Here we simulate it with structured log messages.
     *
     * @param orderId    the completed order
     * @param customerId the customer to notify
     * @param message    the notification message
     */
    public void notifyUser(Long orderId, Long customerId, String message) {
        log.info("=== STEP 6: Sending notification for order {} ===", orderId);
        log.info("  [EMAIL] To: customer-{}@example.com", customerId);
        log.info("  [SMS]   Sending SMS to customer {}", customerId);
        log.info("  [PUSH]  Push notification: '{}'", message);
        log.info("  Notification sent successfully to customer {} for order {}", customerId, orderId);
    }
}
