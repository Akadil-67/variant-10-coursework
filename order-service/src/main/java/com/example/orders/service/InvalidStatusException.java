package com.example.orders.service;

public class InvalidStatusException extends RuntimeException {
    public InvalidStatusException(String value) {
        super("Unknown order status: " + value);
    }
}
