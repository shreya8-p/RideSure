# RideSure

![CI](https://github.com/shreya8-p/RideSure/actions/workflows/ci.yml/badge.svg)

A learning project inspired by how insurance systems work: a two-wheeler
insurance backend made of two Spring Boot services, built step by step to
practise Java, Spring Boot, Docker and Kubernetes.

## Architecture

```mermaid
flowchart LR
    Client([Client]) -->|REST| Policy[policy-service]
    Policy -->|REST: create invoice on activation| Billing[billing-service]
    Policy --> PolicyDB[(policy-db<br/>PostgreSQL)]
    Billing --> BillingDB[(billing-db<br/>PostgreSQL)]
```

Each service owns its own database. They only talk over HTTP.

## What it does
- **policy-service:** create a quote with an automatically calculated premium
  (3% of vehicle value), then activate or cancel it (QUOTED -> ACTIVE -> CANCELLED)
- **billing-service:** creates one invoice per policy; invoices can be paid
- Activating a policy calls billing to create its invoice. If billing is down,
  activation fails with **503** and the policy stays QUOTED (the change is rolled
  back), so retrying is always safe.
- Clear errors: 400 (validation), 404 (not found), 409 (invalid state change),
  503 (billing unavailable)

## Tech stack
Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, Actuator,
JUnit 5, Testcontainers, Docker, Docker Compose, GitHub Actions, Kubernetes (kind)

## Run everything with Docker
    docker compose up -d --build

- policy-service: http://localhost:8081
- billing-service: http://localhost:8090

## Run on Kubernetes (kind)
    docker build -t ridesure-policy-service:local .
    docker build -t ridesure-billing-service:local ./billing-service
    kind load docker-image ridesure-policy-service:local --name <your-cluster-name>
    kind load docker-image ridesure-billing-service:local --name <your-cluster-name>
    kubectl apply -f k8s/
    kubectl port-forward -n ridesure svc/policy-service 8083:80

Postgres data lives on PersistentVolumeClaims, so it survives pod restarts.

## Run tests
Needs Docker running (Testcontainers starts a throwaway Postgres).

    .\mvnw.cmd test
    cd billing-service
    .\mvnw.cmd test

## API

**policy-service**

| Method | Path | Purpose |
|---|---|---|
| POST | /api/policies | Create a quote |
| GET | /api/policies/{id} | Get a policy |
| POST | /api/policies/{id}/activate | Activate (creates the invoice) |
| POST | /api/policies/{id}/cancel | Cancel a policy |

**billing-service**

| Method | Path | Purpose |
|---|---|---|
| POST | /api/invoices | Create an invoice (idempotent per policy) |
| GET | /api/invoices/{id} | Get an invoice |
| POST | /api/invoices/{id}/pay | Mark an invoice as paid |

## Design decisions
- Flyway owns each schema; Hibernate only validates it
- Money uses BigDecimal / numeric, never double
- Business rules live inside the entities, not in controllers
- Billing has a unique `policy_id`, so retried calls never create duplicate invoices
- REST calls to billing have timeouts, so a slow billing service can't hang activation
- Settings come from environment variables, with local defaults
- Kubernetes: ConfigMaps for config, Secrets for credentials, readiness and
  liveness probes on Actuator endpoints, everything in its own namespace

## Possible next steps
Replace the REST call with events (Kafka), add authentication, add API docs (Swagger).