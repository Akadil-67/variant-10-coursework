package com.example.orders.api.v3;

import java.net.URI;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = AsyncPaymentController.class)
class V3Errors {
    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail problem(ResponseStatusException error) {
        var body = ProblemDetail.forStatusAndDetail(error.getStatusCode(), error.getReason());
        String code = switch (error.getStatusCode().value()) {
            case 404 -> "V3_RESOURCE_NOT_FOUND";
            case 409 -> "PAYMENT_CONFLICT";
            case 503 -> "PAYMENT_QUEUE_UNAVAILABLE";
            default -> "INVALID_REQUEST";
        };
        body.setType(URI.create("urn:orders:problem:" + code.toLowerCase(java.util.Locale.ROOT)));
        body.setProperty("code", code);
        return body;
    }

    @ExceptionHandler(org.springframework.web.bind.MissingRequestHeaderException.class)
    ProblemDetail missingHeader(org.springframework.web.bind.MissingRequestHeaderException error) {
        return problem(new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Idempotency-Key is required"));
    }
}
