package com.example.orders.service;

import com.example.orders.domain.Order;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private final Map<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public long nextId() {
        return sequence.incrementAndGet();
    }

    public Order save(Order order) {
        store.put(order.id(), order);
        return order;
    }

    public Optional<Order> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Order> findAll() {
        List<Order> all = new ArrayList<>(store.values());
        all.sort(Comparator.comparing(Order::id));
        return all;
    }

    public boolean deleteById(long id) {
        return store.remove(id) != null;
    }
}
