package com.example.cleanarch.domain.exception;

/**
 * Excepcion de dominio: se lanza cuando se busca un pedido que no existe.
 * Vive en el dominio porque expresa una regla de negocio ("el pedido debe existir"),
 * no un detalle tecnico como un error HTTP 404.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("No se encontro el pedido con id: " + id);
    }
}
