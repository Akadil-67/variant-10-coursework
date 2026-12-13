package com.example.orders.async;

import com.example.orders.service.PaymentGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentQueue {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentQueue.class);
    private final ObjectMapper mapper;
    private final PaymentGateway gateway;
    private final Path file;
    private Snapshot state;

    public PaymentQueue(ObjectMapper mapper, PaymentGateway gateway,
                        @Value("${payments.queue.path:data/v3-payments.json}") String path) throws IOException {
        this.mapper = mapper;
        this.gateway = gateway;
        this.file = Path.of(path).toAbsolutePath();
        state = Files.exists(file) ? mapper.readValue(file.toFile(), Snapshot.class)
                : new Snapshot(Map.of(), Map.of());
        var recovered = new LinkedHashMap<>(state.operations());
        recovered.replaceAll((id, op) -> op.status() == Status.PROCESSING ? op.with(Status.REVIEW_REQUIRED) : op);
        if (!recovered.equals(state.operations())) save(state.orders(), recovered);
    }

    public synchronized Order create(String item, int quantity) {
        long id;
        do {
            id = java.util.concurrent.ThreadLocalRandom.current().nextLong(1L << 50, 1L << 52);
        } while (state.orders().containsKey(id));
        var order = new Order(id, item, quantity);
        var orders = new LinkedHashMap<>(state.orders());
        orders.put(id, order);
        save(orders, state.operations());
        return order;
    }

    public synchronized Operation submit(long orderId, String key) {
        if (!state.orders().containsKey(orderId)) throw notFound();
        for (Operation op : state.operations().values()) {
            if (op.key().equals(key)) {
                if (op.orderId() == orderId) return op;
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Key already belongs to another order");
            }
            if (op.orderId() == orderId)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already has a payment operation");
        }
        var op = new Operation(UUID.randomUUID().toString(), orderId, key, Status.PENDING);
        replace(op);
        return op;
    }

    public synchronized Operation find(String id) {
        var op = state.operations().get(id);
        if (op == null) throw notFound();
        return op;
    }

    @Scheduled(fixedDelayString = "${payments.queue.poll-ms:500}", initialDelayString = "${payments.queue.poll-ms:500}")
    public void processNext() {
        Work work = claim();
        if (work == null) return;
        Status status;
        try {
            status = gateway.pay(work.operation().orderId(), work.amount()).approved()
                    ? Status.SUCCEEDED : Status.DECLINED;
        } catch (RuntimeException failure) {
            // An ambiguous result must never trigger a blind retry after the adapter returns.
            LOG.warn("Manual reconciliation required for {}", work.operation().id(), failure);
            status = Status.REVIEW_REQUIRED;
        }
        finish(work.operation().with(status));
    }

    private synchronized Work claim() {
        for (Operation op : state.operations().values()) {
            if (op.status() == Status.PENDING) {
                replace(op.with(Status.PROCESSING));
                return new Work(op, state.orders().get(op.orderId()).quantity() * 100);
            }
        }
        return null;
    }

    private synchronized void finish(Operation op) {
        replace(op);
    }

    private void replace(Operation op) {
        var operations = new LinkedHashMap<>(state.operations());
        operations.put(op.id(), op);
        save(state.orders(), operations);
    }

    private void save(Map<Long, Order> orders, Map<String, Operation> operations) {
        var next = new Snapshot(orders, operations);
        Path temp = null;
        try {
            Files.createDirectories(file.getParent());
            temp = Files.createTempFile(file.getParent(), "v3-", ".tmp");
            byte[] json = mapper.writeValueAsBytes(next);
            try (var output = java.nio.channels.FileChannel.open(temp, StandardOpenOption.WRITE)) {
                var buffer = java.nio.ByteBuffer.wrap(json);
                while (buffer.hasRemaining()) output.write(buffer);
                output.force(true);
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            state = next;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Payment queue unavailable", ex);
        } finally {
            if (temp != null) {
                try { Files.deleteIfExists(temp); }
                catch (IOException ex) { LOG.warn("Unable to remove temporary queue file", ex); }
            }
        }
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
    }

    public enum Status { PENDING, PROCESSING, SUCCEEDED, DECLINED, REVIEW_REQUIRED }
    public record Order(long id, String item, int quantity) {}
    public record Operation(String id, long orderId, String key, Status status) {
        Operation with(Status status) { return new Operation(id, orderId, key, status); }
    }
    record Snapshot(Map<Long, Order> orders, Map<String, Operation> operations) {}
    private record Work(Operation operation, int amount) {}
}
