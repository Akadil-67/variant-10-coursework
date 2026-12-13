package com.example.orders.api.v1;

import io.swagger.v3.oas.annotations.media.Schema;
/**
 * v1 API-дағы тапсырыс көрінісі.
 *
 * @param id тапсырыстың бірегей идентификаторы
 * @param customer тапсырыс берушінің толық аты
 * @param item тауар атауы
 * @param quantity тауар саны, кемінде бір
 * @param status тапсырыс күйі кіші әріппен
 */
@Schema(description = "v1 API-дағы тапсырыс көрінісі.")
public record OrderResponseV1(
        @Schema(description = "Тапсырыстың бірегей идентификаторы", example = "42")
        Long id,
        @Schema(description = "Тапсырыс берушінің толық аты", example = "Асан Омар")
        String customer,
        @Schema(description = "Тауар атауы", example = "Кітап")
        String item,
        @Schema(description = "Тауар саны, кемінде бір", example = "2")
        int quantity,
        @Schema(description = "Тапсырыс күйі кіші әріппен", example = "paid")
        String status) {}
