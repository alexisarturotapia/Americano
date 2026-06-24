package com.example.cleanarch.application.usecase;

import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.domain.exception.OrderNotFoundException;
import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class CancelOrderUseCase {

    private final OrderRepository orderRepository;

    public CancelOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse execute(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.cancel();
        Order updated = orderRepository.save(order);

        return OrderResponse.from(updated);
    }
}
