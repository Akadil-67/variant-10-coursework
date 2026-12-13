package com.example.orders.service;

public class OrderAlreadyPaidException extends RuntimeException {
    public OrderAlreadyPaidException(long id) {
        super("Order " + id + " is already paid");
    }
}
