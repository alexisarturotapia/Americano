package com.example.cleanarch.application.dto;

import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de salida. Convierte una entidad de dominio (Order) en una
 * representacion estable para quien consuma el caso de uso.
 *
 * Importante: esto evita que el dominio "se filtre" hacia afuera con
 * detalles internos, y desacopla la API publica de los cambios internos
 * del modelo de dominio.
 */
public record OrderResponse(
        Long id,
        String customerName,
        List<ItemView> items,
        String status,
        BigDecimal total,
        LocalDateTime createdAt
) {
    public record ItemView(String productName, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {
    }

    public static OrderResponse from(Order order) {
        List<ItemView> itemViews = order.getItems().stream()
                .map(OrderResponse::toItemView)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                itemViews,
                order.getStatus().name(),
                order.calculateTotal(),
                order.getCreatedAt()
        );
    }

    private static ItemView toItemView(OrderItem item) {
        return new ItemView(item.getProductName(), item.getUnitPrice(), item.getQuantity(), item.subtotal());
    }
}
