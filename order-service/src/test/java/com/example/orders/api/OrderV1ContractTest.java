package com.example.orders.api;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.orders.api.v1.OrderControllerV1;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.service.OrderNotFoundException;
import com.example.orders.service.OrderService;
import com.example.orders.service.PaymentServiceUnavailableException;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderControllerV1.class)
class OrderV1ContractTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    OrderService service;

    private Order sampleOrder() {
        return new Order(1L, "Akadil", "Turganbay", "Laptop", 1, OrderStatus.PAID,
                Instant.parse("2026-12-07T10:00:00Z"));
    }

    @Test
    void v1KeepsCustomerFieldAndLowercaseStatus() throws Exception {
        when(service.getById(1L)).thenReturn(sampleOrder());

        mvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customer").value("Akadil Turganbay"))
                .andExpect(jsonPath("$.item").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.status").value("paid"))
                .andExpect(jsonPath("$.firstName").doesNotExist());
    }

    @Test
    void v1ResponseCarriesDeprecationHeaders() throws Exception {
        when(service.getById(1L)).thenReturn(sampleOrder());

        mvc.perform(get("/api/v1/orders/1"))
                .andExpect(header().string("Deprecation", "@1796601600"))
                .andExpect(header().exists("Sunset"))
                .andExpect(header().string("Link", "</api/v2/orders/1>; rel=\"successor-version\""));
    }

    @Test
    void v1AcceptsCustomerInRequest() throws Exception {
        when(service.create("Akadil", "Turganbay", "Laptop", 1)).thenReturn(sampleOrder());

        mvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customer\":\"Akadil Turganbay\",\"item\":\"Laptop\",\"quantity\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer").value("Akadil Turganbay"));
    }

    @Test
    void notFoundIsProblemJsonWithCode() throws Exception {
        when(service.getById(anyLong())).thenThrow(new OrderNotFoundException(999));

        mvc.perform(get("/api/v1/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validationErrorIsProblemJsonWithCode() throws Exception {
        mvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customer\":\"Akadil\",\"quantity\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.item").exists())
                .andExpect(jsonPath("$.errors.quantity").exists());
    }

    @Test
    void paymentServiceDownGives503() throws Exception {
        when(service.pay(1L)).thenThrow(new PaymentServiceUnavailableException("down", null));

        mvc.perform(post("/api/v1/orders/1/pay"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("PAYMENT_SERVICE_UNAVAILABLE"));
    }
}
