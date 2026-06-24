package com.example.cleanarch.application.usecase;

import com.example.cleanarch.application.dto.CreateOrderCommand;
import com.example.cleanarch.application.dto.OrderItemRequest;
import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.model.OrderItem;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * CASO DE USO: Crear un pedido.
 *
 * Esta clase pertenece a la capa de APLICACION. Su trabajo es ORQUESTAR:
 *  1. Recibe datos simples (Command/DTO).
 *  2. Construye objetos de dominio (que se autovalidan).
 *  3. Aplica reglas de negocio si hace falta.
 *  4. Le pide al puerto (OrderRepository) que persista.
 *  5. Devuelve una respuesta (DTO) hacia afuera.
 *
 * NOTA: depende de OrderRepository (la INTERFAZ del dominio), nunca de una
 * implementacion JPA concreta. @Service es la unica "mancha" de Spring aqui,
 * y es minima: solo registra la clase como bean.
 */
@Service
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;

    public CreateOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse execute(CreateOrderCommand command) {
        List<OrderItem> items = command.items().stream()
                .map(this::toDomainItem)
                .toList();

        Order order = Order.create(command.customerName(), items);
        Order savedOrder = orderRepository.save(order);

        return OrderResponse.from(savedOrder);
    }

    private OrderItem toDomainItem(OrderItemRequest request) {
        return new OrderItem(request.productName(), request.unitPrice(), request.quantity());
    }
}
