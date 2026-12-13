package com.example.orders.api.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.net.URI;
import java.util.Map;

/**
 * OpenAPI-да көрсетілетін RFC 9457 жауабының сыртқы пішімі.
 * {@link ApiExceptionHandler} кеңейту өрістерін JSON түбіріне шығарады.
 */
@Schema(description = "RFC 9457 қатесі. code және errors JSON түбірінде беріледі.")
public record ApiProblem(
        @Schema(description = "Қате түрін анықтайтын URI") URI type,
        @Schema(description = "Қатенің қысқаша атауы") String title,
        @Schema(description = "HTTP статус коды") int status,
        @Schema(description = "Нақты қатенің түсіндірмесі") String detail,
        @Schema(description = "Қате болған сұраныстың URI-і") URI instance,
        @Schema(description = "Клиент өңдей алатын тұрақты қате коды") String code,
        @Schema(description = "Өрістердің қате хабарлары, тек валидация қателерінде беріледі")
        Map<String, String> errors) {}
