package com.ordermangementsystem.order.inventory.service;

import com.ordermangementsystem.order.inventory.model.Product;
import com.ordermangementsystem.order.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;

    /**
     * Step 3: Deduct the ordered quantity from the product's stock.
     *
     * @param orderId   the order requesting the stock
     * @param productId the product whose stock should be deducted
     * @param quantity  the number of units to deduct
     * @throws RuntimeException if product is not found or stock is insufficient
     */
    @Transactional
    public void deductStock(Long orderId, Long productId, int quantity) {
        log.info("=== STEP 3: Deducting stock for order {} (product {}, qty {}) ===", orderId, productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        if (product.getStock() < quantity) {
            throw new RuntimeException(
                    String.format("Insufficient stock for product %d. Requested: %d, Available: %d",
                            productId, quantity, product.getStock()));
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        log.info("  Stock for product '{}' (id={}) reduced by {}. Remaining stock: {}",
                product.getName(), productId, quantity, product.getStock());
    }
}
