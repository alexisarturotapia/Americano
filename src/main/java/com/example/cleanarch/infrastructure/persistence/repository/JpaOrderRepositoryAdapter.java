package com.example.cleanarch.infrastructure.persistence.repository;

import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.repository.OrderRepository;
import com.example.cleanarch.infrastructure.persistence.entity.OrderEntity;
import com.example.cleanarch.infrastructure.persistence.mapper.OrderPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ADAPTADOR (Adapter) de salida.
 *
 * Esta clase IMPLEMENTA el puerto OrderRepository definido en el dominio,
 * usando Spring Data JPA como tecnologia concreta.
 *
 * Aqui se cumple la regla de dependencia de Clean Architecture:
 *   infraestructura --> depende de --> dominio (implementa su interfaz)
 *   dominio          --> NO depende de --> infraestructura
 *
 * Si mañana queremos cambiar de JPA/H2 a MongoDB, solo se crea OTRO
 * adaptador que implemente OrderRepository. El dominio y los casos de uso
 * no se tocan en absoluto.
 */
@Repository
public class JpaOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataRepository;

    public JpaOrderRepositoryAdapter(SpringDataOrderRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = OrderPersistenceMapper.toEntity(order);
        OrderEntity saved = springDataRepository.save(entity);
        return OrderPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return springDataRepository.findById(id)
                .map(OrderPersistenceMapper::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return springDataRepository.findAll().stream()
                .map(OrderPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }
}
