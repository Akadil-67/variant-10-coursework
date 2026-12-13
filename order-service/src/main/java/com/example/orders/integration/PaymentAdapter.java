package com.example.orders.integration;

import com.example.orders.service.PaymentGateway;
import com.example.orders.service.PaymentResult;
import com.example.orders.service.PaymentServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
class PaymentAdapter implements PaymentGateway {

    private final RestClient client;

    PaymentAdapter(@Qualifier("paymentClient") RestClient client) {
        this.client = client;
    }

    @Override
    @Retry(name = "payment", fallbackMethod = "unavailable")
    @CircuitBreaker(name = "payment")
    public PaymentResult pay(long orderId, int amount) {
        PaymentResponseDto dto = client.post()
                .uri("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentRequestDto(orderId, amount))
                .retrieve()
                .body(PaymentResponseDto.class);
        return toDomain(dto);
    }

    PaymentResult toDomain(PaymentResponseDto dto) {
        if (dto == null || dto.status() == null) {
            throw new PaymentServiceUnavailableException("Payment service returned an empty response", null);
        }
        return switch (dto.status()) {
            case "PAID" -> new PaymentResult(true);
            case "DECLINED" -> new PaymentResult(false);
            default -> throw new PaymentServiceUnavailableException(
                    "Payment service returned unknown status: " + dto.status(), null);
        };
    }

    public PaymentResult unavailable(long orderId, int amount, ResourceAccessException cause) {
        throw new PaymentServiceUnavailableException("Payment service is not reachable", cause);
    }

    public PaymentResult unavailable(long orderId, int amount, HttpServerErrorException cause) {
        throw new PaymentServiceUnavailableException("Payment service failed: " + cause.getStatusCode(), cause);
    }

    public PaymentResult unavailable(long orderId, int amount, CallNotPermittedException cause) {
        throw new PaymentServiceUnavailableException("Payment circuit breaker is open", cause);
    }
}
