# Saga E-commerce — Orchestration Pattern

E-commerce demo using the **Saga Pattern (orchestration)**: Spring Boot microservices, Apache Kafka, MySQL (database-per-service), all running in Docker Compose.

Unlike [saga_choreography](../saga_choreography), a central **saga-orchestrator** owns the workflow: it sends commands and reacts to replies. Participant services (payment, inventory, shipping) do not listen to each other.

## Architecture

```
Client → API Gateway (8080)
           ├── product-service (8081) → product_db
           └── order-service (8082)   → order_db
                    ↓ order.created
              saga-orchestrator (8086) → orchestrator_db
                    ↓ cmd.payment.process
              payment-service (8083) → payment_db
                    ↓ payment.completed
              saga-orchestrator
                    ↓ cmd.inventory.reserve
              inventory-service (8084) → inventory_db
                    ↓ inventory.reserved
              saga-orchestrator
                    ↓ cmd.shipping.create
              shipping-service (8085) → shipping_db
                    ↓ shipping.created
              saga-orchestrator → cmd.order.complete → order COMPLETED
```

On failure, the orchestrator drives compensation in reverse order (release stock → refund → cancel order).

## Services

| Service | Port | Database |
|---------|------|----------|
| api-gateway | 8080 | — |
| product-service | 8081 | product_db |
| order-service | 8082 | order_db |
| payment-service | 8083 | payment_db |
| inventory-service | 8084 | inventory_db |
| shipping-service | 8085 | shipping_db |
| saga-orchestrator | 8086 | orchestrator_db |
| kafka-ui | 8090 | — |

## Getting started

```bash
cd docker
docker compose up --build
```

Wait until all services are healthy (~2–3 minutes on first build).

### Kafka UI

Browse topics, messages (JSON), and consumer groups at **http://localhost:8090**. The UI connects to the cluster via `kafka:29092` inside Docker.

Useful saga topics to inspect: `order.created`, `cmd.payment.process`, `payment.completed`, `cmd.inventory.reserve`, `inventory.reserved`, `cmd.shipping.create`, `shipping.created`, `cmd.order.complete`.

## API

### List products

```bash
curl http://localhost:8080/api/products
```

### Place an order (happy path)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [
      {"productId": 1, "quantity": 1}
    ]
  }'
```

### Check order status

```bash
curl http://localhost:8080/api/orders/{orderId}
```

Poll until status is `COMPLETED` or `CANCELLED`.

## Test scenarios (compensations)

Add `simulateFailureStep` to the order request body:

| Value | Effect |
|-------|--------|
| `payment` | Payment failed → order `CANCELLED` |
| `inventory` | Reserve failed → refund → `CANCELLED` |
| `shipping` | Shipping failed → release stock → refund → `CANCELLED` |

```bash
# Payment failure
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [{"productId": 1, "quantity": 1}],
    "simulateFailureStep": "payment"
  }'

# Inventory failure
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [{"productId": 1, "quantity": 1}],
    "simulateFailureStep": "inventory"
  }'

# Shipping failure
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [{"productId": 1, "quantity": 1}],
    "simulateFailureStep": "shipping"
  }'

# Insufficient stock
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [{"productId": 1, "quantity": 9999}]
  }'
```

## Kafka topics

**Commands (orchestrator → participants)**

- `cmd.payment.process` / `cmd.payment.refund`
- `cmd.inventory.reserve` / `cmd.inventory.release`
- `cmd.shipping.create`
- `cmd.order.complete` / `cmd.order.cancel`

**Events / replies**

- `order.created` (order → orchestrator)
- `payment.completed` / `payment.failed` / `payment.refunded`
- `inventory.reserved` / `inventory.failed` / `inventory.released`
- `shipping.created` / `shipping.failed`

## Local build (without Docker)

```bash
mvn clean package -DskipTests
```

Requires MySQL on `localhost:3306` and Kafka on `localhost:9092`.

## Stack

- Java 21, Spring Boot 4.1.0, Spring Cloud 2025.1.2
- Spring Data JPA, Flyway, Spring Kafka
- MySQL 9, Apache Kafka 4.3.1 (KRaft, no ZooKeeper)
- Docker Compose

## Project structure

```
saga-common/          # shared commands, events, DTOs
product-service/
order-service/
payment-service/
inventory-service/
shipping-service/
saga-orchestrator/    # central saga state machine
api-gateway/
docker/               # docker-compose.yml + DB init
```
