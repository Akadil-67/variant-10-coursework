package com.example.orders.async;

import com.example.orders.service.PaymentResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.*;

class PaymentQueueTest {
    @TempDir Path temp;

    @Test void pendingSurvivesRestartAndDuplicateDoesNotChargeTwice() throws Exception {
        String file = temp.resolve("queue.json").toString();
        var calls = new AtomicInteger();
        com.example.orders.service.PaymentGateway gateway = (id, amount) -> {
            calls.incrementAndGet();
            return new PaymentResult(true);
        };
        var first = new PaymentQueue(new ObjectMapper(), gateway, file);
        long id = first.create("Book", 1).id();
        var operation = first.submit(id, "repeat");
        assertThat(operation.status()).isEqualTo(PaymentQueue.Status.PENDING);
        assertThat(calls).hasValue(0);
        var restarted = new PaymentQueue(new ObjectMapper(), gateway, file);
        assertThat(restarted.submit(id, "repeat").id()).isEqualTo(operation.id());
        assertThatThrownBy(() -> restarted.submit(id, "other")).isInstanceOf(ResponseStatusException.class);
        restarted.processNext();
        restarted.processNext();
        assertThat(restarted.find(operation.id()).status()).isEqualTo(PaymentQueue.Status.SUCCEEDED);
        assertThat(calls).hasValue(1);
    }

    @Test void ambiguousFailureRequiresReviewAndIsNotBlindlyRetried() throws Exception {
        var calls = new AtomicInteger();
        var queue = new PaymentQueue(new ObjectMapper(), (id, amount) -> {
            calls.incrementAndGet();
            throw new IllegalStateException("simulation");
        }, temp.resolve("queue.json").toString());
        var op = queue.submit(queue.create("Book", 1).id(), "key");
        queue.processNext();
        queue.processNext();
        assertThat(queue.find(op.id()).status()).isEqualTo(PaymentQueue.Status.REVIEW_REQUIRED);
        assertThat(calls).hasValue(1);
    }
}
