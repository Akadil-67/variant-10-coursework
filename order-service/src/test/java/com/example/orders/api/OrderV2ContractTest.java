package com.example.orders.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.orders.api.v2.OrderControllerV2;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.service.OrderService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderControllerV2.class)
class OrderV2ContractTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    OrderService service;

    @Test
    void v2SplitsNameAndAddsCreatedAt() throws Exception {
        when(service.getById(1L)).thenReturn(new Order(1L, "Akadil", "Turganbay", "Laptop", 1,
                OrderStatus.PAID, Instant.parse("2026-12-07T10:00:00Z")));

        mvc.perform(get("/api/v2/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Akadil"))
                .andExpect(jsonPath("$.lastName").value("Turganbay"))
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.customer").doesNotExist())
                .andExpect(header().doesNotExist("Deprecation"))
                .andExpect(header().doesNotExist("Sunset"));
    }
}
