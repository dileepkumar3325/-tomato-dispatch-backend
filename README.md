# Tomato Dispatch Backend

Java 21 / Spring Boot backend starter for high-volume food dispatch. Modules are separated by API, service, domain, persistence, security and infrastructure.

## Run locally

Requirements: Docker, Java 21, Maven.

```bash
docker compose up -d
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/docs

Environment variables:
- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `RABBIT_HOST`, `RABBIT_PORT`, `RABBIT_USER`, `RABBIT_PASSWORD`
- `JWT_SECRET` (use a random secret of at least 32 bytes)
- `WEBHOOK_SECRET` (evaluation deployment: `whsec_aiopen_r2_test`)
- `EVAL_ENABLED=true` only on the evaluation deployment

## API contract

- `POST /api/auth/register`, `POST /api/auth/login`
- `POST /api/orders` with `Idempotency-Key`
- `POST /api/orders/{id}/status`
- `POST /api/riders/{id}/location`
- `GET /api/riders/{id}/offers`
- `POST /api/riders/{id}/offers/{offerId}/accept`
- `GET /api/orders/{id}`
- `GET /api/orders/{id}/track` (SSE)
- `POST /api/payments/webhook` with `X-Signature`
- `POST /api/support/ask`
- `POST /api/eval/actors` (only when `EVAL_ENABLED=true`)

## Webhook signature

Header format: `t=<unix-seconds>,v1=<hex HMAC-SHA256(secret, "<t>.<raw-body>")>`.
The timestamp tolerance is five minutes. Event IDs are persisted to prevent replay. Set `WEBHOOK_SECRET=whsec_aiopen_r2_test` for the evaluator.

## Dispatch and concurrency notes

READY orders are published to RabbitMQ; the HTTP status request does not search for riders. The worker queries Redis GEO for nearby riders and locks the order and rider rows before creating an offer or accepting it. Acceptance checks the offer deadline, order assignment and rider capacity in a transaction. The database order lock serializes competing acceptances for the same order.

For a production deployment, add a durable transactional outbox for READY events, a scheduled offer-expiry/re-dispatch worker, Redis heartbeat sweeper, DB-level unique partial constraints for one live offer per order, and a Redis Lua/SQL atomic capacity reservation for multi-instance dispatch. The worker includes a one-second expiry sweep: expired offers are marked EXPIRED and dispatch is retried. The starter uses database row locks for per-order/per-rider serialization; for multi-instance throughput, add a transactional outbox, a partial unique index for a single live offer per order, and an atomic conditional capacity reservation.

## Important implementation boundary

This repository is a runnable architectural starter, not a certified production deployment. The eval actor hook creates rider records and issues signed JWTs for all generated actors; it is disabled unless EVAL_ENABLED=true. The support endpoint grounds answers in the order record and returns a status-based delay explanation; it is deterministic rather than an external LLM agent. SSE subscription is implemented; publish location/status events from the location and order services to complete end-to-end live movement. Offer expiry scheduling and automatic next-rider retry are documented hardening items and should be completed before claiming the full 30-second retry SLA.

## Walkthrough: key design decisions

1. **No double assignment:** acceptance takes a pessimistic write lock on the order row and verifies `rider_id IS NULL` before assignment. Concurrent acceptors serialize; only the first can transition the order.
2. **Late acceptance:** `expiresAt` is checked on accept. An expired offer is rejected; an expiry worker must mark it expired and enqueue dispatch again.
3. **Location scale:** each 5-second ping updates a Redis GEO member and a TTL heartbeat; PostgreSQL is not written for every coordinate. A 60-second heartbeat cutoff excludes silent riders.
4. **Capacity:** active order count is checked and incremented while holding a rider row lock. For multi-order acceptance, use a single atomic conditional SQL update (`active_orders < capacity`) or Redis Lua reservation.
5. **Payment:** HMAC covers the exact raw request body and timestamp; constant-time comparison and a persisted event ID provide signature and replay protection.
