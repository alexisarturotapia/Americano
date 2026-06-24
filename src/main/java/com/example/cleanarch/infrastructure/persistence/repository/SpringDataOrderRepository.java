package com.example.cleanarch.infrastructure.persistence.repository;

import com.example.cleanarch.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio tecnico de Spring Data JPA.
 * Esto es un detalle de infraestructura: el dominio JAMAS ve esta interfaz.
 */
public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, Long> {
}
