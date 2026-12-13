package com.example.orders.api.v1;

import com.example.orders.api.common.ApiProblem;
import com.example.orders.api.common.OrderMapper;
import com.example.orders.api.common.StatusRequest;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.service.InvalidStatusException;
import com.example.orders.service.OrderAlreadyPaidException;
import com.example.orders.service.OrderNotFoundException;
import com.example.orders.service.OrderService;
import com.example.orders.service.PaymentServiceUnavailableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * v1 API толық атты бір өрісте, ал тапсырыс күйін кіші әріппен береді.
 */
@Tag(name = "Тапсырыстар v1", description = "Тапсырыстардың ескі келісімшарты. Жаңа клиенттер v2 тобын пайдалана алады.")
@RestController
@RequestMapping("/api/v1/orders")
public class OrderControllerV1 {

    private final OrderService service;

    /**
     * Нұсқаланған HTTP келісімшартын ортақ бизнес сервисіне байланыстырады.
     *
     * @param service тапсырыс әрекеттерін орындайтын қызмет
     */
    public OrderControllerV1(OrderService service) {
        this.service = service;
    }

    /**
     * Жаңа тапсырысты тіркеп, Location тақырыбында оның мекенжайын береді.
     *
     * @param request тапсырыс беруші, тауар және саны
     * @return 201 жауабы, Location тақырыбы және сақталған тапсырыс
     */
    @Operation(summary = "Тапсырысты тіркеу",
            description = "Жаңа тапсырысты тіркеп, Location тақырыбында оның мекенжайын береді.", deprecated = true)
    @ApiResponse(responseCode = "201", description = "Тапсырыс тіркелді",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponseV1.class)))
    @ApiResponse(responseCode = "400", description = "Міндетті өріс толтырылмаған, саны жарамсыз немесе JSON қате",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @PostMapping
    public ResponseEntity<OrderResponseV1> create(@Valid @RequestBody OrderRequestV1 request) {
        String[] name = OrderMapper.splitName(request.customer());
        Order order = service.create(name[0], name[1], request.item(), request.quantity());
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.id()))
                .body(OrderMapper.toV1(order));
    }

    /**
     * Күй сүзгісі берілмесе, барлық тапсырысты қайтарады.
     *
     * @param status міндетті емес күй сүзгісі
     * @return идентификатор бойынша реттелген тапсырыстар
     * @throws InvalidStatusException күйдің мәні танылмаса
     */
    @Operation(summary = "Тапсырыстар тізімі",
            description = "Күй сүзгісі берілмесе, барлық тапсырысты қайтарады.", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Тапсырыстар тізімі",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = OrderResponseV1.class))))
    @ApiResponse(responseCode = "400", description = "Тапсырыс күйі танылмады (INVALID_STATUS)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @GetMapping
    public List<OrderResponseV1> list(
            @Parameter(description = "Күй бойынша міндетті емес сүзгі", example = "PAID")
            @RequestParam(required = false) String status) {
        OrderStatus filter = status == null ? null : OrderStatus.parse(status);
        return service.list(filter).stream().map(OrderMapper::toV1).toList();
    }

    /**
     * Сақталған тапсырысты толық деректерімен қайтарады.
     *
     * @param id тапсырыс идентификаторы
     * @return сұралған тапсырыс
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    @Operation(summary = "Тапсырысты идентификатор бойынша алу",
            description = "Сақталған тапсырысты толық деректерімен қайтарады.", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Тапсырыс табылды",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponseV1.class)))
    @ApiResponse(responseCode = "404", description = "Тапсырыс табылмады (ORDER_NOT_FOUND)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @GetMapping("/{id}")
    public OrderResponseV1 get(
            @Parameter(description = "Тапсырыс идентификаторы", example = "1") @PathVariable long id) {
        return OrderMapper.toV1(service.getById(id));
    }

    /**
     * Сұраныс денесіндегі күйді сақтайды және жаңартылған көріністі қайтарады.
     *
     * @param id тапсырыс идентификаторы
     * @param request сақталатын тапсырыс күйі
     * @return күйі жаңартылған тапсырыс
     * @throws InvalidStatusException күй танылмаса
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    @Operation(summary = "Тапсырыс күйін өзгерту",
            description = "Сұраныс денесіндегі күйді сақтайды және жаңартылған көріністі қайтарады.", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Тапсырыс күйі жаңартылды",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponseV1.class)))
    @ApiResponse(responseCode = "400", description = "Күй бос, танылмады немесе JSON қате",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @ApiResponse(responseCode = "404", description = "Тапсырыс табылмады (ORDER_NOT_FOUND)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @PutMapping("/{id}/status")
    public OrderResponseV1 updateStatus(
            @Parameter(description = "Тапсырыс идентификаторы", example = "1") @PathVariable long id,
            @Valid @RequestBody StatusRequest request) {
        return OrderMapper.toV1(service.updateStatus(id, OrderStatus.parse(request.status())));
    }

    /**
     * Тапсырысты идентификаторы бойынша жояды.
     *
     * @param id жойылатын тапсырыстың идентификаторы
     * @return денесі жоқ 204 жауабы
     * @throws OrderNotFoundException тапсырыс табылмаса
     */
    @Operation(summary = "Тапсырысты жою",
            description = "Тапсырысты идентификаторы бойынша жояды.", deprecated = true)
    @ApiResponse(responseCode = "204", description = "Тапсырыс жойылды", content = @Content)
    @ApiResponse(responseCode = "404", description = "Тапсырыс табылмады (ORDER_NOT_FOUND)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Тапсырыс идентификаторы", example = "1") @PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Төлем сервисіне сұраныс жібереді және оның шешімінен кейін тапсырыс күйін сақтайды. Күтілетін күйлер: paid немесе payment_failed.
     *
     * @param id төленетін тапсырыстың идентификаторы
     * @return төлем нәтижесі сақталған тапсырыс
     * @throws OrderNotFoundException тапсырыс табылмаса
     * @throws OrderAlreadyPaidException тапсырыс бұрын төленсе
     * @throws PaymentServiceUnavailableException төлем ақауы адаптерде өңделсе
     */
    @Operation(summary = "Тапсырысты төлеу",
            description = "Төлем сервисіне сұраныс жібереді және оның шешімінен кейін тапсырыс күйін сақтайды. Күтілетін күйлер: paid немесе payment_failed.", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Төлем нәтижесі сақталды: мақұлданды немесе қабылданбады",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = OrderResponseV1.class)))
    @ApiResponse(responseCode = "404", description = "Тапсырыс табылмады (ORDER_NOT_FOUND)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @ApiResponse(responseCode = "409", description = "Тапсырыс бұрын төленген (ORDER_ALREADY_PAID)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @ApiResponse(responseCode = "503", description = "Төлем сервисі қолжетімсіз (PAYMENT_SERVICE_UNAVAILABLE)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    @PostMapping("/{id}/pay")
    public OrderResponseV1 pay(
            @Parameter(description = "Тапсырыс идентификаторы", example = "1") @PathVariable long id) {
        return OrderMapper.toV1(service.pay(id));
    }
}
