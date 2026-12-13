package com.example.orders.api.common;

import com.example.orders.api.v1.OrderResponseV1;
import com.example.orders.api.v2.OrderResponseV2;
import com.example.orders.domain.Order;

public final class OrderMapper {

    private OrderMapper() {}

    public static OrderResponseV1 toV1(Order o) {
        String customer = o.lastName().isEmpty() ? o.firstName() : o.firstName() + " " + o.lastName();
        return new OrderResponseV1(o.id(), customer, o.item(), o.quantity(),
                o.status().name().toLowerCase());
    }

    public static OrderResponseV2 toV2(Order o) {
        return new OrderResponseV2(o.id(), o.firstName(), o.lastName(), o.item(),
                o.quantity(), o.status(), o.createdAt());
    }

    public static String[] splitName(String fullName) {
        String[] parts = fullName.trim().split("\\s+", 2);
        return new String[] {parts[0], parts.length > 1 ? parts[1] : ""};
    }
}
