package com.example.orders.api.common;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Тапсырыстың күйін өзгертуге арналған сұраныс.
 *
 * @param status тапсырыс күйі, регистр ескерілмейді
 */
@Schema(description = "Тапсырыстың күйін өзгертуге арналған сұраныс.")
public record StatusRequest(
        @Schema(description = "Тапсырыс күйі, регистр ескерілмейді", example = "PAID")
        @NotBlank(message = "status must not be blank") String status) {}
