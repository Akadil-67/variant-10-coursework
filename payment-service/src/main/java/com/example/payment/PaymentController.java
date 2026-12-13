package com.example.payment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PaymentController {

    public record PaymentRequest(@Min(1) long orderId, @Min(1) int amount) {}

    public record Payment(long orderId, int amount, String status) {}

    private final Map<Long, Payment> payments = new ConcurrentHashMap<>();
    private final AtomicLong delayMs = new AtomicLong(0);
    private final AtomicBoolean failing = new AtomicBoolean(false);

    @PostMapping("/payments")
    public ResponseEntity<Payment> create(@Valid @RequestBody PaymentRequest request) throws InterruptedException {
        if (delayMs.get() > 0) {
            Thread.sleep(delayMs.get());
        }
        if (failing.get()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulated failure");
        }
        Payment existing = payments.get(request.orderId());
        if (existing != null) {
            return ResponseEntity.ok(existing);
        }
        String status = request.amount() > 10000 ? "DECLINED" : "PAID";
        Payment payment = new Payment(request.orderId(), request.amount(), status);
        payments.put(request.orderId(), payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    @GetMapping("/payments/{orderId}")
    public Payment get(@PathVariable long orderId) {
        Payment payment = payments.get(orderId);
        if (payment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
        return payment;
    }

    @PostMapping("/admin/delay/{ms}")
    public String setDelay(@PathVariable long ms) {
        delayMs.set(ms);
        return "delay=" + ms + "ms";
    }

    @PostMapping("/admin/fail/{value}")
    public String setFail(@PathVariable boolean value) {
        failing.set(value);
        return "failing=" + value;
    }
}
