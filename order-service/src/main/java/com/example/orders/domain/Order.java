package com.example.orders.domain;

import java.time.Instant;

public record Order(Long id, String firstName, String lastName, String item,
                    int quantity, OrderStatus status, Instant createdAt) {

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, firstName, lastName, item, quantity, newStatus, createdAt);
    }
}
