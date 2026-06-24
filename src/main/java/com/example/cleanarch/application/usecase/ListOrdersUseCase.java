package com.example.cleanarch.application.usecase;

import com.example.cleanarch.application.dto.OrderResponse;
import com.example.cleanarch.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> execute() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }
}
