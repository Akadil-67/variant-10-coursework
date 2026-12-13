# ADR-003 шешімін кодпен салыстыру

Бұрынғы [ADR-003](ADR-003.md) шешімінің қолданыстағы кодқа сәйкестігі тексерілді.

| ADR тармағы | Кодтағы дәлел |
|---|---|
| Сервис төлемді порт арқылы шақырады | [OrderService](../../order-service/src/main/java/com/example/orders/service/OrderService.java) тек `PaymentGateway` портына сүйенеді. Оны [PaymentAdapter](../../order-service/src/main/java/com/example/orders/integration/PaymentAdapter.java) іске асырады. |
| Сыртқы DTO адаптерде қалады | `PaymentRequestDto` және `PaymentResponseDto` интеграция пакетінде. Сервиске тек `PaymentResult` қайтады. |
| Қосылу 1 с, оқу 2 с, ең көбі 3 әрекет және circuit breaker | Мәндер [application.yml](../../order-service/src/main/resources/application.yml) ішінде берілген. [IntegrationConfig](../../order-service/src/main/java/com/example/orders/config/IntegrationConfig.java) тайм-ауттарды қолданады, адаптерде `@Retry` және `@CircuitBreaker` бар. |
| Қолжетімсіздік кезінде 503 | [ApiExceptionHandler](../../order-service/src/main/java/com/example/orders/api/common/ApiExceptionHandler.java) `PaymentServiceUnavailableException` қатесін `503 PAYMENT_SERVICE_UNAVAILABLE` жауабына аударады. |

Шешімнің осы тармақтары кодқа сәйкес. ADR-003 мәтіні мен күйі сақталды.
