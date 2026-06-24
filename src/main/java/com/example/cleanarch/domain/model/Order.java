package com.example.cleanarch.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad de dominio PURA.
 *
 * Punto clave de Clean Architecture: esta clase no conoce nada de Spring,
 * JPA, REST ni ningun framework. Es codigo Java plano (POJO) que representa
 * un concepto del NEGOCIO y contiene sus propias reglas (invariantes).
 *
 * Si mañana cambiamos de Spring Boot a otro framework, o de base de datos
 * a MongoDB, esta clase NO CAMBIA NI UNA LINEA.
 */
public class Order {

    private final Long id;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(Long id, String customerName, List<OrderItem> items,
                 OrderStatus status, LocalDateTime createdAt) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Un pedido debe tener al menos un item");
        }
        this.id = id;
        this.customerName = customerName;
        this.items = new ArrayList<>(items);
        this.status = Objects.requireNonNullElse(status, OrderStatus.PENDING);
        this.createdAt = Objects.requireNonNullElse(createdAt, LocalDateTime.now());
    }

    /** Factory estatico para crear un pedido nuevo (regla de negocio de creacion). */
    public static Order create(String customerName, List<OrderItem> items) {
        return new Order(null, customerName, items, OrderStatus.PENDING, LocalDateTime.now());
    }

    /**
     * Regla de negocio: total = suma de (precio * cantidad) de cada item.
     * El calculo vive en el dominio, NO en un controller ni en un service "anémico".
     */
    public BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Regla de negocio: solo se puede confirmar un pedido si esta PENDING.
     */
    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Solo se puede confirmar un pedido en estado PENDING. Estado actual: " + status);
        }
        this.status = OrderStatus.CONFIRMED;
    }

    /**
     * Regla de negocio: no se puede cancelar un pedido ya entregado.
     */
    public void cancel() {
        if (status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("No se puede cancelar un pedido ya entregado");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
