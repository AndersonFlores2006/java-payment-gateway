# Java Payment Gateway

Billing & Subscription Gateway construido con **Java 21 + Spring Boot 3**, siguiendo principios de **DDD / Clean Architecture**.

## Features

- Gestión de planes (Free, Pro, Enterprise)
- Ciclo de vida completo de suscripciones (trial, active, cancelled)
- Prorrateo automático al cambiar de plan
- Generación de invoices en PDF (OpenPDF)
- Webhooks idempotentes
- Seguridad con JWT + API Keys
- Rate limiting con Bucket4j
- Multi-moneda

## Arquitectura

```
src/main/java/com/anderson/payment/
├── domain/           # Entidades, enums, repositorios (interfaces)
├── application/      # Casos de uso, DTOs, servicios de aplicación
├── infrastructure/   # Implementaciones: JPA, Security, PDF, Webhooks
└── interfaces/       # Controllers REST, Exception Handlers
```

## Requisitos

- Java 21
- Maven 3.9+
- PostgreSQL 16 (o Docker/Podman)

## Ejecutar localmente

1. Base de datos:
   ```bash
   docker compose up -d postgres
   # o con Podman:
   podman-compose up -d postgres
   ```

2. Aplicación:
   ```bash
   ./mvnw spring-boot:run
   # o con Maven instalado:
   mvn spring-boot:run
   ```

3. Probar:
   ```bash
   curl http://localhost:8080/api/v1/plans
   ```

## Ejecutar con Podman (todo el stack)

```bash
podman-compose up --build
```

O si usas podman con compatibilidad Docker:
```bash
podman compose up --build
```

La API estará disponible en `http://localhost:8080/api/v1`.

## Endpoints principales

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | /plans | Listar planes |
| POST | /subscriptions | Crear suscripción |
| POST | /subscriptions/{id}/change-plan | Cambiar de plan |
| POST | /subscriptions/{id}/cancel | Cancelar suscripción |
| GET | /invoices/customer/{customerId} | Ver invoices |
| POST | /webhooks/generic | Recibir webhook (idempotente) |
| POST | /auth/token?username=demo | Generar JWT de prueba |

## Testing

```bash
mvn test
```

Tests incluyen Testcontainers para integración con PostgreSQL.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA + PostgreSQL
- Spring Security + JWT
- OpenPDF
- Flyway
- Bucket4j (Rate Limiting)
- Testcontainers + JUnit 5
