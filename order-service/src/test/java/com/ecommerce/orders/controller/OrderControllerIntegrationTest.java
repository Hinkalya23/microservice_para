package com.ecommerce.orders.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import com.ecommerce.orders.dto.ProductAvailabilityResponse;
import com.ecommerce.orders.dto.ProductResponse;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestTemplate restTemplate;

    @Test
    void shouldCreateOrderAndReadByUser() throws Exception {
        when(restTemplate.getForObject(eq("http://localhost:8082/api/products/2/availability?quantity=1"), eq(ProductAvailabilityResponse.class)))
                .thenReturn(new ProductAvailabilityResponse(2L, true, 10));
        when(restTemplate.getForObject(eq("http://localhost:8082/api/products/2"), eq(ProductResponse.class)))
                .thenReturn(new ProductResponse(2L, "Phone", "Desc", BigDecimal.valueOf(100), 10));
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.PUT), any(), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(restTemplate.postForObject(any(String.class), any(), eq(Void.class))).thenReturn(null);

        String payload = """
                {
                  \"userId\": 1,
                  \"productId\": 2,
                  \"quantity\": 1
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"));

        mockMvc.perform(get("/api/orders").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldValidateOrderPayload() throws Exception {
        String payload = """
                {
                  \"userId\": null,
                  \"productId\": null,
                  \"quantity\": 0
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
