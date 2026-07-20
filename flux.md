# Microservices Overview

## General flow

The client hits **api-gateway** → creates orders via **order-service** → **saga-orchestrator** drives the steps (payment → inventory → shipping) → the order ends as `COMPLETED` or `CANCELLED`.

---

## `api-gateway` (8080)

**HTTP entry point** for the client.

- Spring Cloud Gateway (WebFlux)
- Routes:
  - `/api/products/**` → `product-service`
  - `/api/orders/**` → `order-service`
- No database; does not participate in the saga

---

## `product-service` (8081) → `product_db`

**Product catalog** (read-only for this demo).

- Exposes `GET /api/products` and `GET /api/products/{id}`
- Stores seeded products (Laptop, Mouse, etc.) with price and informational stock
- **Not part of the saga** — only provides data for order pricing
- No Kafka

---

## `order-service` (8082) → `order_db`

**Orders — saga entry point.**

**On create (`POST /api/orders`):**
1. Fetches products from `product-service`
2. Calculates the total amount
3. Saves the order with status `PENDING`
4. Publishes `order.created` to Kafka

**At saga completion (commands from the orchestrator):**
- `cmd.order.complete` → status `COMPLETED`
- `cmd.order.cancel` → status `CANCELLED`

Also exposes `GET /api/orders/{id}` for polling.

---

## `saga-orchestrator` (8086) → `orchestrator_db`

**Saga brain — central orchestrator.**

- Listens to `order.created` and all replies (`payment.*`, `inventory.*`, `shipping.*`)
- Persists state in `saga_instances` (step, status, context JSON)
- Sends commands to participants:

```
PAYMENT → INVENTORY → SHIPPING → COMPLETE
```

**Happy path:**
1. `order.created` → `cmd.payment.process`
2. `payment.completed` → `cmd.inventory.reserve`
3. `inventory.reserved` → `cmd.shipping.create`
4. `shipping.created` → `cmd.order.complete`

**Compensation (on failure):**
- Inventory fail → refund → cancel order
- Shipping fail → release stock → refund → cancel order
- Payment fail → cancel order

No business API — Kafka + Actuator only.

---

## `payment-service` (8083) → `payment_db`

**Payment processing.**

- Listens: `cmd.payment.process`, `cmd.payment.refund`
- Publishes: `payment.completed`, `payment.failed`, `payment.refunded`
- Failure simulation: `simulateFailureStep=payment`
- Does not know about inventory/shipping — only executes orchestrator commands

---

## `inventory-service` (8084) → `inventory_db`

**Stock reservation.**

- Listens: `cmd.inventory.reserve`, `cmd.inventory.release`
- Publishes: `inventory.reserved`, `inventory.failed`, `inventory.released`
- Reserves stock with pessimistic locking on `product_stock`
- Failure simulation: `simulateFailureStep=inventory` or quantity too large
- Compensation (`release`) only on orchestrator command

---

## `shipping-service` (8085) → `shipping_db`

**Shipping.**

- Listens: `cmd.shipping.create`
- Publishes: `shipping.created`, `shipping.failed`
- Generates a `trackingId` (e.g. `TRK-A1B2C3D4`)
- Failure simulation: `simulateFailureStep=shipping`

---

## `saga-common` (library, not a microservice)

**Shared code** across all services:

- DTOs (`OrderItemDto`)
- Events (`OrderCreatedEvent`, `PaymentCompletedEvent`, …)
- Commands (`ProcessPaymentCommand`, `ReserveInventoryCommand`, …)
- Kafka topic constants (`KafkaTopics`)

---

## Orchestration vs choreography

| Aspect | Orchestration (this project) | Choreography (sibling) |
|--------|------------------------------|------------------------|
| Workflow | Centralized in `saga-orchestrator` | Distributed — each service reacts to the previous event |
| Communication | Commands + replies via orchestrator | Peer-to-peer over Kafka |
| Compensation | Orchestrator decides the order | Each service publishes compensation events |

---

## One-line summary

| Service | Role |
|---------|------|
| **api-gateway** | HTTP proxy |
| **product-service** | Product catalog |
| **order-service** | Creates orders, starts the saga, updates final status |
| **saga-orchestrator** | State machine + compensation |
| **payment-service** | Charge / refund |
| **inventory-service** | Reserve / release stock |
| **shipping-service** | Create shipment |
