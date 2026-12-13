package com.example.orders.api.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import com.example.orders.domain.OrderStatus;
import java.time.Instant;

/**
 * v2 API-дағы тапсырыс көрінісі.
 *
 * @param id тапсырыстың бірегей идентификаторы
 * @param firstName тапсырыс берушінің аты
 * @param lastName тапсырыс берушінің тегі
 * @param item тауар атауы
 * @param quantity тауар саны, кемінде бір
 * @param status тапсырыс күйі
 * @param createdAt тапсырыстың utc бойынша тіркелген уақыты
 */
@Schema(description = "v2 API-дағы тапсырыс көрінісі.")
public record OrderResponseV2(
        @Schema(description = "Тапсырыстың бірегей идентификаторы", example = "42")
        Long id,
        @Schema(description = "Тапсырыс берушінің аты", example = "Асан")
        String firstName,
        @Schema(description = "Тапсырыс берушінің тегі", example = "Омар")
        String lastName,
        @Schema(description = "Тауар атауы", example = "Кітап")
        String item,
        @Schema(description = "Тауар саны, кемінде бір", example = "2")
        int quantity,
        @Schema(description = "Тапсырыс күйі", example = "PAID")
        OrderStatus status,
        @Schema(description = "Тапсырыстың UTC бойынша тіркелген уақыты", example = "2026-12-09T08:00:00Z")
        Instant createdAt) {}
