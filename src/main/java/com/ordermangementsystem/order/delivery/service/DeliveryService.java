package com.ordermangementsystem.order.delivery.service;

import com.ordermangementsystem.order.delivery.model.Delivery;
import com.ordermangementsystem.order.delivery.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    /**
     * Step 4: Initiate the delivery process for the given order.
     * Creates a Delivery record with status INITIATED.
     *
     * @param orderId the order to start delivery for
     */
    @Transactional
    public void startDelivery(Long orderId) {
        log.info("=== STEP 4: Starting delivery for order {} ===", orderId);

        Delivery delivery = Delivery.builder()
                .orderId(orderId)
                .status("INITIATED")
                .startedAt(LocalDateTime.now())
                .build();

        Delivery saved = deliveryRepository.save(delivery);
        log.info("  Delivery record created (id={}) for order {}. Status: INITIATED", saved.getId(), orderId);
    }
}
