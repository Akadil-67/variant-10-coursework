package com.example.orders.api.v3;

import com.example.orders.async.PaymentQueue;
import com.example.orders.async.PaymentQueue.Operation;
import com.example.orders.async.PaymentQueue.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v3")
public class AsyncPaymentController {
    private final PaymentQueue queue;

    public AsyncPaymentController(PaymentQueue queue) { this.queue = queue; }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentQueue.Order create(@Valid @RequestBody CreateOrder request) {
        return queue.create(request.item(), request.quantity());
    }

    @PostMapping("/orders/{id}/pay")
    public ResponseEntity<PaymentView> submit(@PathVariable long id,
            @RequestHeader("Idempotency-Key") String key) {
        if (key.isBlank() || key.length() > 128)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid idempotency key");
        Operation operation = queue.submit(id, key);
        return ResponseEntity.accepted().location(URI.create("/api/v3/payment-operations/" + operation.id()))
                .body(PaymentView.of(operation));
    }

    @GetMapping("/payment-operations/{id}")
    public PaymentView find(@PathVariable String id) {
        return PaymentView.of(queue.find(id));
    }

    public record CreateOrder(@NotBlank @Size(max=100) String item, @Min(1) @Max(1_000_000) int quantity) {}
    public record PaymentView(String operationId, long orderId, Status status) {
        static PaymentView of(Operation op) { return new PaymentView(op.id(), op.orderId(), op.status()); }
    }
}
