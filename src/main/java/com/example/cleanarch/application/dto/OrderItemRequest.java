package com.example.cleanarch.application.dto;

import java.math.BigDecimal;

/**
 * DTO de entrada para crear un item de pedido.
 * Pertenece a la capa de APLICACION (no al dominio ni a la web).
 */
public record OrderItemRequest(
        String productName,
        BigDecimal unitPrice,
        int quantity
) {
}
