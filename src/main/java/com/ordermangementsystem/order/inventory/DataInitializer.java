package com.ordermangementsystem.order.inventory;

import com.ordermangementsystem.order.inventory.model.Product;
import com.ordermangementsystem.order.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    /**
     * Seeds the database with sample products on startup so inventory checks work
     * out of the box when you test the order flow.
     */
    @Bean
    public CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                log.info("Seeding product catalogue...");

                productRepository.save(Product.builder()
                        .name("Wireless Headphones")
                        .stock(100)
                        .price(79.99)
                        .build());

                productRepository.save(Product.builder()
                        .name("Mechanical Keyboard")
                        .stock(50)
                        .price(149.99)
                        .build());

                productRepository.save(Product.builder()
                        .name("USB-C Hub")
                        .stock(200)
                        .price(39.99)
                        .build());

                log.info("Seeded {} products into the database.", productRepository.count());
                log.info("Use productId 1, 2, or 3 in your order requests.");
            }
        };
    }
}
