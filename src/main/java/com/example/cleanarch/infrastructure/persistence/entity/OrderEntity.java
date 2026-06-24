package com.example.cleanarch.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA. Pertenece a INFRAESTRUCTURA, no al dominio.
 *
 * Por que existe una entidad separada de Order (dominio) si parecen iguales?
 * Porque sus razones de cambio son distintas (principio de responsabilidad
 * unica a nivel arquitectonico):
 *  - Order (dominio) cambia cuando cambian las REGLAS DE NEGOCIO.
 *  - OrderEntity (esta clase) cambia cuando cambian DETALLES DE PERSISTENCIA
 *    (un indice, una columna, el motor de BD, etc).
 *
 * Mezclarlas acopla el negocio a JPA y es un olor de arquitectura comun.
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItemEntity> items = new ArrayList<>();

    protected OrderEntity() {
        // Requerido por JPA
    }

    public OrderEntity(Long id, String customerName, String status, LocalDateTime createdAt) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void addItem(OrderItemEntity item) {
        item.setOrder(this);
        this.items.add(item);
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemEntity> getItems() { return items; }
}
