package com.example.orders.api.v1;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * v1 API-да толық аты бір өрісте берілетін тапсырыс сұранысы.
 *
 * @param customer тапсырыс берушінің толық аты
 * @param item тауар атауы
 * @param quantity тауар саны, кемінде бір
 */
@Schema(description = "v1 API-да толық аты бір өрісте берілетін тапсырыс сұранысы.")
public record OrderRequestV1(
        @Schema(description = "Тапсырыс берушінің толық аты", example = "Асан Омар")
        @NotBlank(message = "customer must not be blank") String customer,
        @Schema(description = "Тауар атауы", example = "Кітап")
        @NotBlank(message = "item must not be blank") String item,
        @Schema(description = "Тауар саны, кемінде бір", example = "2")
        @Min(value = 1, message = "quantity must be at least 1") int quantity) {}
