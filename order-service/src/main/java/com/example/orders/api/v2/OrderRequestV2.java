package com.example.orders.api.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * v2 API-да аты мен тегі бөлек берілетін тапсырыс сұранысы.
 *
 * @param firstName тапсырыс берушінің аты
 * @param lastName тапсырыс берушінің тегі
 * @param item тауар атауы
 * @param quantity тауар саны, кемінде бір
 */
@Schema(description = "v2 API-да аты мен тегі бөлек берілетін тапсырыс сұранысы.")
public record OrderRequestV2(
        @Schema(description = "Тапсырыс берушінің аты", example = "Асан")
        @NotBlank(message = "firstName must not be blank") String firstName,
        @Schema(description = "Тапсырыс берушінің тегі", example = "Омар")
        @NotBlank(message = "lastName must not be blank") String lastName,
        @Schema(description = "Тауар атауы", example = "Кітап")
        @NotBlank(message = "item must not be blank") String item,
        @Schema(description = "Тауар саны, кемінде бір", example = "2")
        @Min(value = 1, message = "quantity must be at least 1") int quantity) {}
