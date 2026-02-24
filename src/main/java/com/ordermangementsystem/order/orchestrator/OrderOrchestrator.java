package com.ordermangementsystem.order.orchestrator;

import com.ordermangementsystem.order.delivery.service.DeliveryService;
import com.ordermangementsystem.order.event.OrderCreatedEvent;
import com.ordermangementsystem.order.inventory.service.InventoryService;
import com.ordermangementsystem.order.model.Order;
import com.ordermangementsystem.order.model.OrderStatus;
import com.ordermangementsystem.order.notification.service.NotificationService;
import com.ordermangementsystem.order.payment.service.PaymentService;
import com.ordermangementsystem.order.repository.OrderRepository;
import com.ordermangementsystem.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderOrchestrator {

    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final DeliveryService deliveryService;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    /**
     * Listens for OrderCreatedEvent and orchestrates Steps 2 → 6 in sequence.
     *
     * Uses NOT_SUPPORTED so this method runs OUTSIDE any Spring-managed
     * transaction.
     * Each individual service method manages its own @Transactional boundary,
     * so exceptions from one step don't corrupt another step's transaction state.
     */
    @EventListener
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void handleOrderCreated(OrderCreatedEvent event) {
        Order order = event.getOrder();
        Long orderId = order.getId();

        log.info("╔══════════════════════════════════════════════════════════╗");
        log.info("║  OMS Orchestrator: Processing order {}                    ", orderId);
        log.info("╚══════════════════════════════════════════════════════════╝");

        try {
            // Step 2: Payment Service — charge money
            paymentService.processPayment(orderId, order.getTotalAmount(), order.getCustomerId());
            orderService.updateStatus(orderId, OrderStatus.PAYMENT_PROCESSED);

            // Step 3: Inventory Service — deduct stock
            inventoryService.deductStock(orderId, order.getProductId(), order.getQuantity());
            orderService.updateStatus(orderId, OrderStatus.STOCK_DEDUCTED);

            // Step 4: Delivery Service — start the delivery process
            deliveryService.startDelivery(orderId);
            orderService.updateStatus(orderId, OrderStatus.DELIVERY_STARTED);

            // Step 5: Order Service — mark the order complete
            orderService.completeOrder(orderId);

            // Step 6: Notification Service — notify the user of order success
            notificationService.notifyUser(
                    orderId,
                    order.getCustomerId(),
                    String.format("Your order #%d has been placed and is on its way!", orderId));

            log.info("╔══════════════════════════════════════════════════════════╗");
            log.info("║  ✅ Order {} successfully completed all 6 steps!          ", orderId);
            log.info("╚══════════════════════════════════════════════════════════╝");

        } catch (Exception ex) {
            log.error("║  ❌ Order {} FAILED: {}", orderId, ex.getMessage());
            log.error("╚══════════════════════════════════════════════════════════╝");
            orderService.failOrder(orderId);
        }
    }
}
