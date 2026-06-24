package com.example.cleanarch.domain.model;

/**
 * Estados posibles de un pedido. Concepto puro de negocio.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    DELIVERED
}
