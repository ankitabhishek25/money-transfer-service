# Money Transfer Service

Production-oriented Java 21 and Spring Boot money transfer service implementing user,
account, currency conversion, and atomic transfer operations.

## Architecture

The application follows Hexagonal Architecture and package-level dependency boundaries:

```mermaid
flowchart LR
    REST[REST Controllers] --> IN[Inbound Ports]
    IN --> APP[Application Services]
    APP --> DOMAIN[Domain Model]
    APP --> OUT[Outbound Ports]
    OUT --> JPA[JPA/PostgreSQL Adapter]
    OUT --> HTTP[RestClient Exchange Adapter]
```

Domain code has no Spring, JPA, HTTP, or persistence dependencies.

## Transfer Workflow

```mermaid
sequenceDiagram
    participant API
    participant App
    participant Exchange
    participant DB

    API->>App: Transfer request
    App->>App: Validate idempotency and account IDs
    App->>Exchange: Fetch rate for cross-currency only
    Exchange-->>App: Domain ExchangeRate
    App->>DB: Begin transaction and lock accounts
    App->>App: Validate policy and current balance
    App->>DB: Debit source and credit destination
    App->>DB: Save transfer history
    DB-->>App: Commit
    App-->>API: Transfer response
```

## Database Relationships

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSFERS : sends
    ACCOUNTS ||--o{ TRANSFERS : receives

    USERS {
        uuid id PK
        varchar name
        varchar email UK
        timestamptz created_at
        timestamptz updated_at
    }

    ACCOUNTS {
        varchar id PK
        uuid user_id FK
        varchar currency
        numeric balance
        varchar business_timezone
        bigint version
    }

    TRANSFERS {
        varchar id PK
        varchar source_account_id FK
        varchar destination_account_id FK
        numeric source_amount
        varchar source_currency
        numeric destination_amount
        varchar destination_currency
        numeric exchange_rate
        varchar status
        varchar idempotency_key UK
        timestamptz created_at
    }
```

## Technology

- Java 21 and Spring Boot 3.5
- Maven
- PostgreSQL 16
- Spring Data JPA
- Flyway
- Bean Validation
- Spring RestClient
- JUnit 5 and Mockito
- WireMock
- Testcontainers
- ArchUnit
- JaCoCo
- Docker and GitHub Actions

## Business Rules

- Transfer amounts are denominated in the source account currency.
- A single transfer cannot exceed 1,000 source-currency units.
- Successful same-source-currency transfers count toward 2,500 units per source
  account and UTC or account-configured business day.
- Cross-currency transfers cannot exceed 500 source-currency units.
- A transfer cannot use the same source and destination account.
- Cross-currency transfers require a positive provider rate.
- Failed transfers do not update balances or count toward limits.
- The reset boundary is midnight in the source account timezone.

## API

Interactive Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`.
The generated OpenAPI document is available at `http://localhost:8080/v3/api-docs`.

### Create User

`POST /api/v1/users`

```json
{
  "name": "Ada Lovelace",
  "email": "ada@example.com"
}
```

### Create Account

`POST /api/v1/accounts`

```json
{
  "userId": "7e1b1d6e-0aaf-45d6-9ac8-31f1eab42f56",
  "currency": "EUR",
  "initialBalance": 1000,
  "timezone": "Europe/Paris"
}
```

### Transfer

`POST /api/v1/transfers`

Optional header: `Idempotency-Key: retry-123`

```json
{
  "sourceAccountId": "ACC-101",
  "destinationAccountId": "ACC-202",
  "amount": 200
}
```

For a cross-currency transfer, the response retains the original exchange rate and
both source and destination amounts.

## Concurrency

Cross-currency exchange rates are retrieved before opening the database transaction.
The transaction then locks both account rows with PostgreSQL `PESSIMISTIC_WRITE`,
orders account IDs deterministically, recalculates daily totals, validates the policy,
updates balances, and saves transfer history before commit.

JPA optimistic version checks provide an additional conflict guard. Concurrent stale
state or lock conflicts return HTTP 409.

## Running Locally

Requirements: Java 21, Maven, and PostgreSQL.

```bash
mvn spring-boot:run
```

Default database:

```text
jdbc:postgresql://localhost:5432/money_transfer
```

## Docker

```bash
docker compose up --build
```

PostgreSQL is published on host port `15432` to avoid conflicts with a local PostgreSQL
instance. The application and PostgreSQL communicate internally on port `5432`.

Stop and remove persistent database data:

```bash
docker compose down -v
```

## Testing

```bash
mvn test
mvn verify
```

Testcontainers integration tests require Docker. If Docker is unavailable, they
skip automatically in this local test configuration.

## Exchange-Rate Configuration

The adapter calls:

```text
GET {baseUrl}/rates/{sourceCurrency}/{destinationCurrency}
```

Expected response:

```json
{
  "sourceCurrency": "EUR",
  "destinationCurrency": "USD",
  "rate": 1.10
}
```

Configure through environment variables:

- `EXCHANGE_RATE_BASE_URL`
- `EXCHANGE_RATE_TIMEOUT_MILLIS`
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

## Error Format

```json
{
  "traceId": "trace-id",
  "status": 400,
  "message": "Request validation failed",
  "timestamp": "2026-12-08T17:00:00Z",
  "fieldErrors": {
    "amount": "must be greater than or equal to 0.01"
  }
}
```

## CI

GitHub Actions builds Java 21, runs Maven tests and verification, and uploads the
JaCoCo report. Secrets and runtime credentials are environment-based and must not
be committed.
