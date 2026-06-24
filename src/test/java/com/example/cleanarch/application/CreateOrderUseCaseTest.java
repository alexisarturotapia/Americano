package com.example.cleanarch.application;

import com.example.cleanarch.application.dto.CreateOrderCommand;
import com.example.cleanarch.application.dto.OrderItemRequest;
import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.application.usecase.CreateOrderUseCase;
import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test del CASO DE USO usando un FAKE de OrderRepository (en memoria),
 * en vez de Mockito o una base de datos real.
 *
 * Esto demuestra el beneficio clave de la Inversion de Dependencias:
 * como el caso de uso solo conoce la INTERFAZ OrderRepository, podemos
 * darle cualquier implementacion -incluida esta, hecha a mano para el test-
 * sin tocar el codigo de produccion.
 */
class CreateOrderUseCaseTest {

    @Test
    void deberiaCrearUnPedidoYPersistirlo() {
        InMemoryOrderRepository fakeRepository = new InMemoryOrderRepository();
        CreateOrderUseCase useCase = new CreateOrderUseCase(fakeRepository);

        CreateOrderCommand command = new CreateOrderCommand(
                "Jorge",
                List.of(new OrderItemRequest("Lampara", new BigDecimal("25.00"), 3))
        );

        OrderResponse response = useCase.execute(command);

        assertNotNull(response.id());
        assertEquals("Jorge", response.customerName());
        assertEquals(new BigDecimal("75.00"), response.total());
        assertEquals(1, fakeRepository.findAll().size());
    }

    /** Fake en memoria del puerto OrderRepository, solo para tests. */
    static class InMemoryOrderRepository implements OrderRepository {
        private final Map<Long, Order> storage = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1);

        @Override
        public Order save(Order order) {
            Long id = order.getId() != null ? order.getId() : sequence.getAndIncrement();
            Order saved = new Order(id, order.getCustomerName(), order.getItems(),
                    order.getStatus(), order.getCreatedAt());
            storage.put(id, saved);
            return saved;
        }

        @Override
        public Optional<Order> findById(Long id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public List<Order> findAll() {
            return new ArrayList<>(storage.values());
        }

        @Override
        public void deleteById(Long id) {
            storage.remove(id);
        }
    }
}
