package com.example.cleanarch.application.usecase;

import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.domain.exception.OrderNotFoundException;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class GetOrderUseCase {

    private final OrderRepository orderRepository;

    public GetOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse execute(Long id) {
        return orderRepository.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
