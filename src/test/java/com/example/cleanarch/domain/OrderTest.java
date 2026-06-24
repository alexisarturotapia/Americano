package com.example.cleanarch.domain;

import com.example.cleanarch.domain.model.Order;
import com.example.cleanarch.domain.model.OrderItem;
import com.example.cleanarch.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test PURO de dominio: no usa @SpringBootTest, no levanta contexto de
 * Spring, no usa base de datos. Se ejecuta en milisegundos.
 *
 * Esto es una de las grandes ventajas de Clean Architecture: la logica
 * de negocio mas importante se testea de forma rapida y aislada.
 */
class OrderTest {

    @Test
    void deberiaCalcularElTotalCorrectamente() {
        Order order = Order.create("Ana", List.of(
                new OrderItem("Teclado", new BigDecimal("50.00"), 2),
                new OrderItem("Mouse", new BigDecimal("20.00"), 1)
        ));

        assertEquals(new BigDecimal("120.00"), order.calculateTotal());
    }

    @Test
    void deberiaEmpezarEnEstadoPending() {
        Order order = Order.create("Luis", List.of(
                new OrderItem("Monitor", new BigDecimal("300.00"), 1)
        ));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void deberiaConfirmarUnPedidoPendiente() {
        Order order = Order.create("Marta", List.of(
                new OrderItem("Silla", new BigDecimal("150.00"), 1)
        ));

        order.confirm();

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void noDeberiaPermitirConfirmarUnPedidoYaConfirmado() {
        Order order = Order.create("Pedro", List.of(
                new OrderItem("Escritorio", new BigDecimal("400.00"), 1)
        ));
        order.confirm();

        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void noDeberiaPermitirPedidosSinItems() {
        assertThrows(IllegalArgumentException.class,
                () -> Order.create("Sofia", List.of()));
    }

    @Test
    void noDeberiaPermitirCancelarUnPedidoEntregado() {
        Order order = new Order(1L, "Carla",
                List.of(new OrderItem("Libro", new BigDecimal("15.00"), 1)),
                OrderStatus.DELIVERED, null);

        assertThrows(IllegalStateException.class, order::cancel);
    }
}
