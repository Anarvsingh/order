package com.ordermangementsystem.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordermangementsystem.order.dto.OrderRequest;
import com.ordermangementsystem.order.dto.OrderResponse;
import com.ordermangementsystem.order.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        @DisplayName("POST /api/orders — full 6-step lifecycle should complete successfully")
        void testFullOrderLifecycle() throws Exception {
                // productId 1 = "Wireless Headphones" seeded by DataInitializer
                OrderRequest request = OrderRequest.builder()
                                .customerId(42L)
                                .productId(1L)
                                .quantity(2)
                                .totalAmount(159.98)
                                .build();

                MvcResult result = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                OrderResponse response = objectMapper.readValue(
                                result.getResponse().getContentAsString(), OrderResponse.class);

                assertThat(response.getId()).isNotNull();
                assertThat(response.getStatus()).isEqualTo(OrderStatus.COMPLETED);
                assertThat(response.getCustomerId()).isEqualTo(42L);
                assertThat(response.getMessage()).contains("successfully");
        }

        @Test
        @DisplayName("GET /api/orders/{id} — should return order details")
        void testGetOrder() throws Exception {
                // Create an order first
                OrderRequest request = OrderRequest.builder()
                                .customerId(99L)
                                .productId(2L)
                                .quantity(1)
                                .totalAmount(149.99)
                                .build();

                MvcResult createResult = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                OrderResponse created = objectMapper.readValue(
                                createResult.getResponse().getContentAsString(), OrderResponse.class);

                // Fetch the order by ID
                mockMvc.perform(get("/api/orders/" + created.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(created.getId()))
                                .andExpect(jsonPath("$.status").value("COMPLETED"));
        }

        @Test
        @DisplayName("POST /api/orders — insufficient stock should mark order FAILED")
        void testOrderFailsOnInsufficientStock() throws Exception {
                OrderRequest request = OrderRequest.builder()
                                .customerId(1L)
                                .productId(3L) // productId 3 = "USB-C Hub" with stock=200
                                .quantity(99999) // Far exceeds stock
                                .totalAmount(9999999.0)
                                .build();

                MvcResult result = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().is5xxServerError())
                                .andReturn();

                String content = result.getResponse().getContentAsString();
                OrderResponse response = objectMapper.readValue(content, OrderResponse.class);
                assertThat(response.getStatus()).isEqualTo(OrderStatus.FAILED);
        }
}
