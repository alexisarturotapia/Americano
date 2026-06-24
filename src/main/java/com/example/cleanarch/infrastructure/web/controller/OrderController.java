package com.example.cleanarch.infrastructure.web.controller;

import com.example.cleanarch.application.dto.CreateOrderCommand;
import com.example.cleanarch.application.dto.OrderItemRequest;
import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.application.usecase.*;
import com.example.cleanarch.infrastructure.web.dto.CreateOrderHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER REST. Pertenece a la capa de INFRAESTRUCTURA (es un detalle:
 * podria ser REST hoy y GraphQL o gRPC mañana sin que el dominio cambie).
 *
 * Su unica responsabilidad: traducir HTTP <-> casos de uso.
 * NO contiene logica de negocio. Solo:
 *   1. Recibe el request HTTP.
 *   2. Lo convierte a un Command/DTO de aplicacion.
 *   3. Llama al caso de uso correspondiente.
 *   4. Devuelve el resultado como respuesta HTTP.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                            GetOrderUseCase getOrderUseCase,
                            ListOrdersUseCase listOrdersUseCase,
                            ConfirmOrderUseCase confirmOrderUseCase,
                            CancelOrderUseCase cancelOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.listOrdersUseCase = listOrdersUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderHttpRequest request) {
        List<OrderItemRequest> items = request.items().stream()
                .map(i -> new OrderItemRequest(i.productName(), i.unitPrice(), i.quantity()))
                .toList();

        CreateOrderCommand command = new CreateOrderCommand(request.customerName(), items);
        OrderResponse response = createOrderUseCase.execute(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(getOrderUseCase.execute(id));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAll() {
        return ResponseEntity.ok(listOrdersUseCase.execute());
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(confirmOrderUseCase.execute(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(cancelOrderUseCase.execute(id));
    }
}
