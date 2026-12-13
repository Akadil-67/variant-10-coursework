package com.example.orders.domain;

import com.example.orders.service.InvalidStatusException;

public enum OrderStatus {
    NEW, PAID, PAYMENT_FAILED, SHIPPED, CANCELLED;

    public static OrderStatus parse(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidStatusException(value);
        }
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException(value);
        }
    }
}
