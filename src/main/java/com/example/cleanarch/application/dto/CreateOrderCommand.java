package com.example.cleanarch.application.dto;

import java.util.List;

/**
 * DTO de entrada del caso de uso "Crear pedido".
 * Es el "input" que recibe la capa de aplicacion, independiente de si
 * vino de un controller REST, un mensaje de cola, o un test.
 */
public record CreateOrderCommand(
        String customerName,
        List<OrderItemRequest> items
) {
}
