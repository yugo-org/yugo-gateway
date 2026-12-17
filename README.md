# yugo-gateway

API gateway for the Yugo transit platform: a single entry point that authenticates, rate limits and routes requests.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 4.0.6](https://img.shields.io/badge/Spring_Boot-4.0.6-6DB33F?logo=springboot&logoColor=white)
![Spring Cloud Gateway](https://img.shields.io/badge/Spring_Cloud_Gateway-WebFlux-6DB33F?logo=spring&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white)
![Eureka](https://img.shields.io/badge/Netflix_Eureka-client-blue)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-green)](LICENSE)

[Yugo overview](https://github.com/yugo-org) · [Architecture](https://github.com/yugo-org#architecture) · [Run the platform](https://github.com/yugo-org/yugo-infra)

## What it does

Clients call this service, and it forwards each request to a backend service discovered through [yugo-eureka](https://github.com/yugo-org/yugo-eureka). It validates JWTs issued by [yugo-auth](https://github.com/yugo-org/yugo-auth), checks the token blacklist in Redis, and passes the caller's identity downstream as headers.

```mermaid
flowchart LR
    C[Web and mobile apps] --> G[yugo-gateway :8080]
    G -->|discovery| E[yugo-eureka]
    G -->|blacklist, rate limits| R[(Redis)]
    G --> A[auth]
    G --> T[trip]
    G --> W[wallet]
    G --> RO[route / routing]
    G --> TK[token]
    G --> TR[tracking]
    G --> AN[analytics]
```

## Features

- JWT validation; sets `X-User-Id`, `X-User-Role` and `X-Org-ID`, overwriting any client-supplied values
- Role checks per route (`RoleFilter`)
- Redis-backed rate limiting, by client IP on public routes and by user on protected ones
- Revoked-token check (the request is allowed through if Redis is unavailable)
- CORS, a 10 MB request size limit and a 15 s upstream timeout
- One Swagger UI for all services at `/docs`

## Tech stack

Java 21, Spring Boot 4.0.6, Spring Cloud 2025.1.1 (Gateway WebFlux, Eureka client), Spring Security, reactive Redis, JJWT, springdoc.

## Getting started

Prerequisites: JDK 21, Redis, a running [yugo-eureka](https://github.com/yugo-org/yugo-eureka) and the services you want to route to.

| Variable | Description |
|---|---|
| `JWT_SECRET` | Required. Base64-encoded signing key, same as yugo-auth |
| `REDIS_HOST` | Redis host (default `yugo-redis`) |
| `REDIS_PORT` | Redis port (default `6379`) |
| `EUREKA_HOST` | Eureka hostname (default `yugo-eureka`) |
| `EUREKA_USER` | Eureka basic-auth user |
| `EUREKA_PASSWORD` | Eureka basic-auth password (match the Eureka server) |
| `ALLOWED_ORIGINS` | Extra CORS origins, comma-separated |

```bash
./mvnw spring-boot:run
```

Docker (run from the directory that contains both `yugo-commons` and `yugo-gateway`):

```bash
docker build -f yugo-gateway/Dockerfile -t yugo-gateway .
```

The image exposes port 8080.

## Routes

| Path | Service | Access |
|---|---|---|
| `/api/v1/auth/**` | yugo-auth | Login, register, refresh, password reset and OTP are public |
| `/api/v1/users/**`, `/organizations/**`, `/operators`, `/verification/**`, `/documents/**` (under `/api/v1`) | yugo-auth | JWT |
| `/api/v1/routes/**`, `/api/v1/stops/**` | yugo-route | GET public, writes `ADMIN` |
| `/api/v1/fares/calculate` | yugo-route | Public |
| `/api/v1/places/**` | yugo-routing | Public |
| `/api/v1/routing/**` | yugo-routing | JWT (`/admin` needs `ADMIN`) |
| `/api/v1/trips/**`, `/vehicles/**`, `/vehicle-trips/**`, `/operator-assignments/**` (under `/api/v1`) | yugo-trip | JWT and role |
| `/api/v1/wallets/**`, `/api/v1/wallet/holds/**`, `/api/v1/ledger/**` | yugo-wallet | JWT and role |
| `/api/v1/webhook/**`, `/api/webhook/**` | yugo-wallet | Public payment callbacks |
| `/api/token/**`, `/api/devices/**` | yugo-token | Mostly JWT and role; token validation is public |
| `/api/v1/tracking/**`, `/ws/tracking/positions` | yugo-tracking | Public position reads and device ingest; the rest JWT |
| `/api/v1/analytics/**` | yugo-analytics | JWT |
| `/public/ping`, `/actuator/health` | gateway | Public |

The full rules are in [`application.yml`](src/main/resources/application.yml).

## Project layout

```
src/main/java/com/yugo/gateway/
  config/   CORS, security, Redis, rate limiting, OpenAPI
  filter/   AuthFilter, RoleFilter
  util/     JWT parsing
  web/      index and ping endpoints
```

## Part of Yugo

Yugo is a smart public transit platform for Kathmandu: NFC/QR fare payment and live bus tracking. See all repositories at https://github.com/yugo-org.

## License

[MIT](LICENSE)
