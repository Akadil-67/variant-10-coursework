package com.example.orders.service;

public interface PaymentGateway {
    PaymentResult pay(long orderId, int amount);
}
