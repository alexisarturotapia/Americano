package com.example.cleanarch.domain.repository;

import com.example.cleanarch.domain.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * PUERTO (Port) de salida.
 *
 * Esta interfaz pertenece al DOMINIO. Define QUE necesita el negocio
 * para persistir pedidos, pero no dice COMO se hace (no hay JPA, no hay SQL).
 *
 * La implementacion real (el "Adapter") vive en la capa de infraestructura
 * y se inyecta gracias a la Inversion de Dependencias:
 *
 *   El dominio NO depende de infraestructura.
 *   La infraestructura SI depende del dominio (implementa esta interfaz).
 *
 * Esto es la regla de dependencia de Clean Architecture: las flechas de
 * dependencia siempre apuntan hacia el centro (dominio).
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findAll();

    void deleteById(Long id);
}
