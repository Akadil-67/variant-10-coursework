package com.example.orders.api.common;

import com.example.orders.service.InvalidStatusException;
import com.example.orders.service.OrderAlreadyPaidException;
import com.example.orders.service.OrderNotFoundException;
import com.example.orders.service.PaymentServiceUnavailableException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String BASE = "https://orders.example/errors/";

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleNotFound(OrderNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Order not found", ex.getMessage(),
                "order-not-found", "ORDER_NOT_FOUND");
    }

    @ExceptionHandler(OrderAlreadyPaidException.class)
    public ProblemDetail handleAlreadyPaid(OrderAlreadyPaidException ex) {
        return problem(HttpStatus.CONFLICT, "Order already paid", ex.getMessage(),
                "order-already-paid", "ORDER_ALREADY_PAID");
    }

    @ExceptionHandler(InvalidStatusException.class)
    public ProblemDetail handleInvalidStatus(InvalidStatusException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid status", ex.getMessage(),
                "invalid-status", "INVALID_STATUS");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed",
                "Request fields are invalid", "validation-failed", "VALIDATION_FAILED");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformed(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Malformed request",
                "Request body is missing or is not valid JSON", "malformed-request", "MALFORMED_REQUEST");
    }

    @ExceptionHandler(PaymentServiceUnavailableException.class)
    public ProblemDetail handleUnavailable(PaymentServiceUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Payment service unavailable",
                "Payment service is not responding, try again later",
                "payment-service-unavailable", "PAYMENT_SERVICE_UNAVAILABLE");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail,
                                         String typeSlug, String code) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setType(URI.create(BASE + typeSlug));
        pd.setProperty("code", code);
        return pd;
    }
}
