package com.example.cleanarch.infrastructure.persistence.mapper;

import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.model.OrderItem;
import com.example.cleanarch.domain.model.OrderStatus;
import com.example.cleanarch.infrastructure.persistence.entity.OrderEntity;
import com.example.cleanarch.infrastructure.persistence.entity.OrderItemEntity;

import java.util.List;

/**
 * Traductor entre el mundo del DOMINIO (Order) y el mundo de PERSISTENCIA
 * (OrderEntity). Es el unico lugar donde ambos modelos se "tocan".
 */
public class OrderPersistenceMapper {

    private OrderPersistenceMapper() {
    }

    public static OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity(
                order.getId(),
                order.getCustomerName(),
                order.getStatus().name(),
                order.getCreatedAt()
        );
        order.getItems().forEach(item ->
                entity.addItem(new OrderItemEntity(item.getProductName(), item.getUnitPrice(), item.getQuantity()))
        );
        return entity;
    }

    public static Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(i -> new OrderItem(i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                .toList();

        return new Order(
                entity.getId(),
                entity.getCustomerName(),
                items,
                OrderStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt()
        );
    }
}
