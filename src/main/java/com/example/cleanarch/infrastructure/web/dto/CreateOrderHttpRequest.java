package com.example.cleanarch.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * DTO de la capa WEB. Es el contrato HTTP publico (request body del POST).
 * Aqui SI tiene sentido usar anotaciones de validacion de Jakarta, porque
 * es justamente el borde de entrada del sistema.
 */
public record CreateOrderHttpRequest(

        @NotBlank(message = "El nombre del cliente es obligatorio")
        String customerName,

        @NotEmpty(message = "Debe incluir al menos un item")
        @Valid
        List<ItemHttpRequest> items
) {
    public record ItemHttpRequest(
            @NotBlank(message = "El nombre del producto es obligatorio")
            String productName,
            java.math.BigDecimal unitPrice,
            int quantity
    ) {
    }
}
