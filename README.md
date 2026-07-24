# AutoDeals

AutoTrader-style car sales and live auction platform.

**Stack:** Angular 20 (standalone + Signals + SSR) · Java Spring Boot 3 (Clean Architecture) · PostgreSQL · Redis · WebSocket/STOMP · GCP Pub/Sub · Stripe · JdbcTemplate analytics

> Backend is **Java Spring Boot only** — no .NET / C#.

---

## Project structure

```
AutoDeals/
├── docker-compose.yml          # PostgreSQL 16 + Redis 7
├── backend/                    # Maven multi-module (Clean Architecture)
│   ├── pom.xml
│   ├── autodeals-domain/       # Entities, value objects, domain events, enums
│   ├── autodeals-application/  # Ports, DTOs, service interfaces, commands
│   ├── autodeals-infrastructure/
│   │   ├── analytics/          # JdbcTemplate high-performance reporting SQL
│   │   ├── auction/            # Redis/in-memory bid cache + AuctionService
│   │   ├── websocket/          # STOMP live bid broadcast
│   │   ├── pubsub/             # GCP Pub/Sub + local fallback
│   │   ├── search/             # JPA Specification dynamic filters
│   │   ├── payment/            # Stripe PaymentIntents
│   │   ├── mail/               # Order confirmation + receipt emails
│   │   ├── security/           # JWT + role-based policies
│   │   ├── commerce/           # Cart, checkout, commission
│   │   └── seed/               # Demo makes, listings, auctions, admin user
│   └── autodeals-api/          # REST controllers + WebSocket endpoints
└── frontend/                   # Angular 20 SSR workspace
    └── src/app/
        ├── core/               # Auth, guards, interceptors, signal services
        ├── layout/             # Main, Portal, Admin shells
        ├── shared/             # Cards, price display, pipes
        └── features/           # Lazy-loaded: home, search, auctions, cart,
                                # checkout, orders, portal, admin, auth
```

---

## Quick start

### One-command launch (recommended)

From the project root, double-click `start-autodeals.cmd` or run:

```powershell
.\start-autodeals.ps1
```

This installs the backend if needed, starts **Spring Boot (:8080)** and **Angular (:4200)**, waits until both are ready, then prints the URLs. Press **Ctrl+C** to stop both. Logs go to `.run-logs/`.

### Manual start

#### 1. Infrastructure (optional for local H2 mode)

```bash
docker compose up -d
```

Local profile defaults to **H2 + in-memory auction cache** so the API starts without Docker.

#### 2. Backend (Java Spring Boot)

```bash
cd backend
mvn install -DskipTests
mvn -pl autodeals-api spring-boot:run "-Dspring-boot.run.profiles=local" "-Dspring-boot.run.mainClass=com.autodeals.api.AutoDealsApplication"
```

- API: http://localhost:8080  
- Swagger: http://localhost:8080/swagger-ui.html  
- WebSocket: `ws://localhost:8080/ws`

**Seeded accounts:**

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@autodeals.com` | `Admin123!` |
| Reviewer | `reviewer@autodeals.com` | `Reviewer123!` |
| Dealer | `dealer@autodeals.com` | `Dealer123!` |
| Buyer | `buyer@autodeals.com` | `Buyer123!` |

### Auction review flow
1. Seller submits an auction with a proposed go-live window → `PENDING_REVIEW`
2. Reviewer approves at `/review` → `SCHEDULED` (Upcoming tab)
3. Scheduler promotes to `LIVE` when start time arrives
4. Rejected auctions stay out of the public Upcoming/Live lists

#### 3. Frontend (Angular 20)

```bash
cd frontend
npm install --legacy-peer-deps
npm start
```

- App: http://localhost:4200

---

## Core features

| Area | Implementation |
|------|----------------|
| **Search** | AutoTrader-style facets (make, model, price, year, fuel, transmission, body, colour, mileage, doors, seats, postcode + radius, keywords) with 300ms debounce |
| **Live auctions** | Redis/in-memory highest-bid cache → PostgreSQL persist → STOMP broadcast → GCP Pub/Sub event (optional) |
| **Analytics** | JdbcTemplate raw SQL with window functions for user + admin dashboards |
| **Commerce** | Cart, checkout, ~2.5% platform commission, Stripe PaymentIntent, receipt (`AD-YYYYMMDD-XXXX`), email confirmation |
| **RBAC** | JWT roles: `ADMIN`, `DEALER`, `PRIVATE_SELLER`, `BUYER` — `@PreAuthorize` + Angular functional guards |
| **Admin portal** | Isolated layout: user bans, report moderation, disputes, fee config, financial reporting |

---

## Configuration

`backend/autodeals-api/src/main/resources/application.yml`:

| Key | Default | Notes |
|-----|---------|-------|
| `autodeals.redis.enabled` | `false` | Set `true` when Redis is up |
| `autodeals.gcp.pubsub.enabled` | `false` | Enable for GCP Pub/Sub |
| `autodeals.stripe.api-key` | placeholder | Set `STRIPE_API_KEY` |
| `autodeals.fees.commission-percent` | `2.5` | Platform fee |

For PostgreSQL + Redis, activate a non-local profile and set:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/autodeals
    username: autodeals
    password: autodeals
  data:
    redis:
      host: localhost
      port: 6379
autodeals:
  redis:
    enabled: true
```

---

## API map (high level)

- `POST /api/auth/register` · `POST /api/auth/login`
- `GET /api/search` · `GET /api/vehicles/{id}` · `GET /api/catalog/makes`
- `GET /api/auctions` · `GET /api/auctions/{id}` · `POST /api/auctions/{id}/bids`
- `GET/POST/DELETE /api/cart/**` · `POST /api/checkout` · `GET /api/orders/**`
- `GET /api/analytics/user` · `GET /api/analytics/admin`
- `GET/POST /api/admin/**` (ADMIN only)

STOMP: connect `/ws`, subscribe `/topic/auction/{auctionId}`, send `/app/auction.bid`.

---

## Tech notes

- **JdbcTemplate** is the Java equivalent of Dapper for read-heavy analytics.
- **Spring WebSocket/STOMP** is the SignalR equivalent for live bidding.
- **GCP Pub/Sub** is wired but off by default (`LocalAuctionEventPublisher` fallback).
