# Clean Architecture Demo — Spring Boot + Java 17

Proyecto didáctico que muestra **Clean Architecture** (Arquitectura Limpia) aplicada a un caso real: gestión de **Pedidos (Orders)**.

## ¿Qué es Clean Architecture, en resumen?

La idea central (de Robert C. Martin / "Uncle Bob") es organizar el código en **capas concéntricas**, donde:

- Las capas internas (dominio) contienen las **reglas de negocio** y son completamente independientes de frameworks, bases de datos o la web.
- Las capas externas (infraestructura) dependen de las internas, **nunca al revés**.
- Esto se logra con **Inversión de Dependencias**: el dominio define interfaces ("puertos"), y la infraestructura las implementa ("adaptadores").

```
┌─────────────────────────────────────────────┐
│            INFRAESTRUCTURA                  │
│   (Spring, JPA, REST, H2 — detalles)         │
│   ┌───────────────────────────────────┐      │
│   │         APLICACIÓN                │      │
│   │   (Casos de uso, orquestación)    │      │
│   │   ┌─────────────────────────┐     │      │
│   │   │       DOMINIO           │     │      │
│   │   │ (Entidades + reglas     │     │      │
│   │   │  de negocio puras)      │     │      │
│   │   └─────────────────────────┘     │      │
│   └───────────────────────────────────┘      │
└─────────────────────────────────────────────┘

Las flechas de dependencia siempre apuntan hacia adentro ➜
```

## Estructura del proyecto

```
src/main/java/com/example/cleanarch/
│
├── domain/                          ← CAPA 1: Dominio (el centro)
│   ├── model/
│   │   ├── Order.java               ← Entidad con reglas de negocio (confirm, cancel, calculateTotal)
│   │   ├── OrderItem.java           ← Value Object
│   │   └── OrderStatus.java         ← Enum de negocio
│   ├── repository/
│   │   └── OrderRepository.java     ← PUERTO (interfaz) — el dominio dice QUÉ necesita
│   └── exception/
│       └── OrderNotFoundException.java
│
├── application/                     ← CAPA 2: Casos de uso
│   ├── usecase/
│   │   ├── CreateOrderUseCase.java
│   │   ├── GetOrderUseCase.java
│   │   ├── ListOrdersUseCase.java
│   │   ├── ConfirmOrderUseCase.java
│   │   └── CancelOrderUseCase.java
│   └── dto/                         ← DTOs de entrada/salida de los casos de uso
│
└── infrastructure/                  ← CAPA 3: Detalles técnicos
    ├── persistence/
    │   ├── entity/                  ← Entidades JPA (separadas del dominio)
    │   ├── repository/
    │   │   ├── SpringDataOrderRepository.java   ← Interfaz técnica de Spring Data
    │   │   └── JpaOrderRepositoryAdapter.java    ← ADAPTADOR: implementa el puerto del dominio
    │   └── mapper/                  ← Traduce entre Order (dominio) y OrderEntity (JPA)
    └── web/
        ├── controller/
        │   └── OrderController.java ← REST, solo traduce HTTP <-> casos de uso
        ├── dto/                      ← DTOs específicos de HTTP (con @NotBlank, etc.)
        └── exception/
            └── GlobalExceptionHandler.java  ← Traduce excepciones de negocio a códigos HTTP
```

## Principio clave: la regla de dependencia

- `domain` no importa **nada** de Spring, JPA, ni de las otras capas.
- `application` solo depende de `domain` (usa `OrderRepository`, la interfaz).
- `infrastructure` depende de `domain` y `application`, implementando sus interfaces.

Por eso `JpaOrderRepositoryAdapter implements OrderRepository`: la infraestructura se "engancha" al dominio, no al revés. Si cambiáramos H2/JPA por MongoDB, solo se reemplaza ese adaptador — el dominio y los casos de uso **no cambian ni una línea**.

## Beneficios que se ven en este proyecto

1. **Tests rápidos y aislados**: `OrderTest` testea las reglas de negocio (`confirm()`, `cancel()`, `calculateTotal()`) sin Spring ni base de datos — corre en milisegundos.
2. **Tests de casos de uso sin mocks pesados**: `CreateOrderUseCaseTest` usa un repositorio "fake" en memoria que implementa la misma interfaz `OrderRepository`, demostrando la inversión de dependencias en acción.
3. **Separación de modelos**: `Order` (dominio) y `OrderEntity` (JPA) son clases distintas a propósito — cambian por razones distintas.
4. **El controller es "tonto"**: `OrderController` no tiene lógica de negocio, solo traduce HTTP a llamadas de casos de uso.

## Cómo ejecutar

```bash
mvn spring-boot:run
```

La app levanta en `http://localhost:8080`, con base de datos H2 en memoria (consola en `/h2-console`).

### Endpoints

| Método | Ruta                          | Descripción                |
|--------|-------------------------------|-----------------------------|
| POST   | `/api/orders`                 | Crear un pedido              |
| GET    | `/api/orders`                 | Listar todos los pedidos     |
| GET    | `/api/orders/{id}`            | Obtener un pedido            |
| POST   | `/api/orders/{id}/confirm`    | Confirmar un pedido          |
| POST   | `/api/orders/{id}/cancel`     | Cancelar un pedido           |

### Ejemplo de request (crear pedido)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Ana",
    "items": [
      { "productName": "Teclado", "unitPrice": 50.00, "quantity": 2 },
      { "productName": "Mouse", "unitPrice": 20.00, "quantity": 1 }
    ]
  }'
```

Respuesta esperada (201 Created):

```json
{
  "id": 1,
  "customerName": "Ana",
  "items": [
    { "productName": "Teclado", "unitPrice": 50.00, "quantity": 2, "subtotal": 100.00 },
    { "productName": "Mouse", "unitPrice": 20.00, "quantity": 1, "subtotal": 20.00 }
  ],
  "status": "PENDING",
  "total": 120.00,
  "createdAt": "2026-06-23T10:00:00"
}
```

Luego puedes confirmarlo:

```bash
curl -X POST http://localhost:8080/api/orders/1/confirm
```

Si intentas confirmarlo de nuevo, obtendrás un `409 Conflict` porque la regla vive en `Order.confirm()` y solo permite confirmar pedidos `PENDING`.

## Tests

```bash
mvn test
```

- `OrderTest`: reglas de negocio puras, sin Spring.
- `CreateOrderUseCaseTest`: caso de uso con repositorio fake en memoria.

## Nota sobre el entorno de generación

Este proyecto fue generado en un entorno sin Maven/JDK de compilación disponible, por lo que **no se pudo compilar ni ejecutar aquí**. El código sigue convenciones estándar de Spring Boot 3.3 / Jakarta EE / Java 17, pero te recomiendo correr `mvn clean verify` localmente para confirmar que todo compila y los tests pasan antes de usarlo como base de un proyecto real.
