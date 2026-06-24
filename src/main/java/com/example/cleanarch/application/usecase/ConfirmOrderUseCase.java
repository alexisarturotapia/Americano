package com.example.cleanarch.application.usecase;

import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.domain.exception.OrderNotFoundException;
import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

/**
 * CASO DE USO: Confirmar un pedido.
 *
 * Notese que la REGLA (no se puede confirmar algo que ya no esta PENDING)
 * vive dentro de Order.confirm(), NO aqui. Este caso de uso solo orquesta:
 * busca, le pide al dominio que aplique la regla, y guarda.
 */
@Service
public class ConfirmOrderUseCase {

    private final OrderRepository orderRepository;

    public ConfirmOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse execute(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.confirm();
        Order updated = orderRepository.save(order);

        return OrderResponse.from(updated);
    }
}
