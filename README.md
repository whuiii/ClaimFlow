# ClaimFlow

A local insurance claims management platform for motor and property claims, supporting claimant self-service, claims officer operations and management oversight.

ClaimFlow brings claim submission, assessment, communication, decision tracking, settlement recording and outstanding liability reporting into a single Angular application backed by Java Spring Boot, PostgreSQL and Apache Kafka.

> **Scope:** This is an assessment MVP, not a production insurance or payment system. It uses synthetic demonstration data for Malaysia and Singapore. No real insurance policies, customer information or payments are involved.

## Contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [Getting started](#getting-started)
- [Demo accounts](#demo-accounts)
- [Demonstration walkthrough](#demonstration-walkthrough)
- [System architecture](#system-architecture)
- [Data model](#data-model)
- [Business rules](#business-rules)
- [REST API reference](#rest-api-reference)
- [Security](#security)
- [Reliability and asynchronous processing](#reliability-and-asynchronous-processing)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [Design decisions](#design-decisions)
- [Known limitations and future improvements](#known-limitations-and-future-improvements)
- [AI-assisted development](#ai-assisted-development)

## Features

| Capability | Claimant | Claims officer | Manager |
| --- | --- | --- | --- |
| Submit motor or property claim | Yes | — | — |
| Track claims and history | Own claims | Assigned market | All markets |
| Respond to information requests | Own claims | — | — |
| View unassigned claim queue | — | Assigned market | Read-only overview |
| Assign claim to self | — | Assigned market | — |
| Assess liability and request information | — | Own assigned claims | — |
| Approve, reject and record settlement | — | Own assigned claims | — |
| View operational dashboard | — | Assigned market | All or selected markets |
| View officer workload and liability | — | Assigned market | All or selected markets |
| Receive and read personal notifications | Yes | Yes | Yes (if generated) |

The manager role is intentionally read-only. Managers can inspect claim details, history and communications but cannot perform officer lifecycle operations. Current notification events target claimants or assigned officers; the manager's notification centre may be empty.

## Technology stack

| Layer | Technology | Purpose |
| --- | --- | --- |
| Frontend | Angular, TypeScript, SCSS, RxJS | Shared role-based web application |
| Backend | Java 21, Spring Boot, Maven Wrapper | REST APIs and domain services |
| Persistence | PostgreSQL 16, Spring Data JPA / Hibernate | Relational data, transactions and reporting |
| Security | Spring Security, BCrypt, HTTP Basic, CSRF | Authentication and authorisation |
| Messaging | Apache Kafka 3.9 (KRaft) | Asynchronous claim events |
| Reliability | Transactional outbox, unique event IDs, JPA optimistic locking | Recoverable publishing and duplicate protection |
| Infrastructure | Docker Compose | Local database and broker |
| Testing | JUnit, Mockito, PostgreSQL integration tests, manual REST/UI tests | Business rules and integration verification |
| Monitoring | Spring Boot Actuator | Local health endpoint |

## Repository structure

```text
ClaimFlow/
├── claims-service/              # Java Spring Boot application
│   ├── src/main/java/com/claims/service/
│   │   ├── auth/
│   │   ├── config/
│   │   ├── user/
│   │   ├── policy/
│   │   ├── claim/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── controller/
│   │   │   └── dto/
│   │   ├── dashboard/
│   │   ├── event/
│   │   ├── notification/
│   │   └── exception/
│   ├── src/main/resources/application.yaml
│   ├── src/test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── claimflow-web/               # Angular application
│   ├── src/app/
│   │   ├── core/                # Models, services, guards, interceptors
│   │   ├── layout/              # Shared workspace shell
│   │   ├── features/            # Auth, claimant, officer, manager, notifications
│   │   └── shared/              # Reusable components and utilities
│   ├── angular.json
│   ├── package.json
│   └── package-lock.json
├── docker-compose.yml
├── .gitignore
├── AI_JOURNAL.md
└── README.md
```

If included, `scripts/test-helpers.ps1` provides a reusable local PowerShell API helper and `docs/` contains supplementary documentation. Neither is needed to start the application.

## Getting started

### Prerequisites

- Java Development Kit (JDK) 21, with `JAVA_HOME` configured.
- Node.js and npm compatible with the Angular version declared in `claimflow-web/package.json`.
- Docker Desktop or Docker Engine with Docker Compose v2.
- Git.
- Internet access for the initial dependency and container image downloads.

Maven and Angular CLI do not need to be installed globally: use the Maven wrapper and the project's npm scripts.

Check the local tools:

```powershell
java -version
node -v
npm -v
docker --version
docker compose version
git --version
```

### 1. Obtain the source code

Clone the submitted repository using its actual Git URL, or open an existing local checkout. Run the following instructions from the repository root. The commands use Windows PowerShell; use `./mvnw` instead of `.\mvnw.cmd` on macOS/Linux.

### 2. Start infrastructure (terminal 1)

```powershell
docker compose up -d
docker compose ps
```

| Component | Local endpoint | Expected container |
| --- | --- | --- |
| PostgreSQL | `localhost:5432` | `claimflow-postgres` |
| Kafka | `localhost:9092` | `claimflow-kafka` |

Wait until PostgreSQL and Kafka are ready to accept connections before starting Spring Boot.

### 3. Start the backend (terminal 2)

From the repository root:

```powershell
cd claims-service
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The `dev` profile enables demonstration data seeding. The application creates/updates the development database schema using Hibernate and seeds missing demo users and policies. Existing demonstration records are retained.

Backend base URL: <http://localhost:8080>

Verify readiness from a separate terminal:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

Expected response when healthy:

```json
{"status":"UP"}
```

### 4. Start the frontend (terminal 3)

From the repository root:

```powershell
cd claimflow-web
npm ci
npm start
```

If the checkout does not contain a lockfile, use `npm install` instead of `npm ci`. Keep the Angular development proxy enabled so relative `/api` requests reach Spring Boot on port 8080. The expected browser entry point is:

**<http://localhost:4200/login>**

Run both the backend and frontend concurrently. No public deployment is necessary.

### Local configuration

| Setting | Development default |
| --- | --- |
| Backend port | `8080` |
| Angular port | `4200` |
| JDBC URL | `jdbc:postgresql://localhost:5432/claimflow` |
| Database name | `claimflow` |
| `DB_USERNAME` | `claimflow` |
| `DB_PASSWORD` | `claimflow_dev` |
| Kafka bootstrap server | `localhost:9092` |
| Kafka event topic | `claim.events` |
| Notification consumer group | `claimflow-notifications` |
| Hibernate schema management | `update` (development only) |
| Database timestamp handling | UTC |

Database defaults are local development values only. If changing credentials, configure both Docker Compose and Spring Boot consistently. Do not use these values or demo user credentials in production.

### Stop the application

Stop Angular and Spring Boot using `Ctrl+C` in their respective terminals. Then run from the repository root:

```powershell
docker compose down
```

This preserves named database volumes. Do not use `docker compose down -v` unless deliberately resetting disposable local data; it deletes Compose-managed volumes and may remove all demo records.

## Demo accounts

All of the following seeded local accounts use the demonstration password **`Demo1234!`**.

| Role | Email | Market scope |
| --- | --- | --- |
| Claimant — Alice Tan | `alice@claimflow.test` | Malaysia |
| Claimant — Bob Lee | `bob@claimflow.test` | Singapore |
| Officer One | `officer1@claimflow.test` | Malaysia |
| Officer Two | `officer2@claimflow.test` | Singapore |
| Claims Manager | `manager@claimflow.test` | All markets |

An additional Malaysian officer, `officer3@claimflow.test`, can be used for concurrency testing if that account has been added to the development seeder. It is not required for the main walkthrough.

### Demonstration policies

| Claimant | Policy number | Type | Currency | Coverage limit |
| --- | --- | --- | --- | ---: |
| Alice | POL-MY-001 | Motor | MYR | 50,000.00 |
| Alice | POL-MY-002 | Property | MYR | 150,000.00 |
| Bob | POL-SG-001 | Motor | SGD | 80,000.00 |

Use an incident date within the selected active policy's coverage period and no later than the current date in its market. Existing seeded policies may retain their original coverage dates across restarts.

## Demonstration walkthrough

### A. Approval and settlement workflow

1. Sign in as Alice and select **Submit claim**.
2. Select POL-MY-001, enter a valid incident date, a claimed amount of MYR 5,000 and a synthetic incident description. Submit the claim and note its reference.
3. Sign out and sign in as Officer One. Open **Claim queue**, locate the new claim, and choose **View → Assign to me**.
4. Under **My assignments**, open the claim and update the estimated liability to MYR 4,500, recording assessment remarks.
5. Request additional information from the claimant.
6. Sign in as Alice, open the notification or claim details, and respond to the request. The claim returns to under review.
7. Sign in as Officer One and approve MYR 4,500 with decision remarks.
8. Record full settlement using the simulated settlement action. No actual funds are transferred.
9. Sign in as Alice to inspect the final status, approved amount, history and notifications.
10. Sign in as the manager and inspect the workload and liability reports. The settled claim should contribute zero outstanding liability.

### B. Rejection workflow

Create a separate demonstration property claim, assign it to Officer One and reject it with a reason. Verify that the claimant sees the rejection reason, the claim is closed and its outstanding liability becomes zero.

### C. Cross-market and access-control demonstration

Sign in as Bob to submit a Singapore claim. Officer Two can access Singapore claims but cannot access Malaysian claims. The manager can view both markets and filter reports, but cannot modify claim lifecycle state. Verify that MYR and SGD exposures are not added together.

### D. Asynchronous notifications

After a lifecycle operation, open the appropriate recipient's notification centre and refresh if needed. Notifications are generated asynchronously; their appearance can lag the successful REST response. Mark a notification as read and verify that the read state persists after signing out and signing back in.

## System architecture

```mermaid
flowchart LR
    U[Claimant / Officer / Manager] --> A[Angular SPA]
    A -->|REST via local proxy| S[Spring Boot modular monolith]
    S --> SEC[Spring Security]
    SEC --> C[Claim and policy services]
    SEC --> D[Dashboard services]
    SEC --> N[Notification API]
    C -->|Claim + history + outbox in one transaction| P[(PostgreSQL)]
    D -->|Read-only aggregate queries| P
    N -->|Read and update recipient notifications| P
    P -->|Pending outbox events| O[Outbox publisher]
    O -->|claim.events| K[Kafka]
    K --> NC[Notification consumer]
    NC -->|Idempotent insert| P
```

All backend modules, the outbox publisher and the notification consumer run inside the same Spring Boot process. PostgreSQL and Kafka run as separate Docker containers. The diagram shows logical responsibilities, not separately deployed microservices.

### Module boundaries

| Module | Responsibility |
| --- | --- |
| `auth`, `config`, `user` | Identity, credentials, role/market access and development configuration |
| `policy` | Policy retrieval and ownership/coverage information |
| `claim` | Submission, assessment, lifecycle transitions, history and communication |
| `dashboard` | Operational summary, officer workload and liability aggregation |
| `event` | Claim event contracts, transactional outbox and Kafka publishing |
| `notification` | Kafka consumption, notification persistence and read tracking |
| `exception` | Consistent API error handling |

### REST versus Kafka

REST is used where callers need an immediate outcome: login, policy retrieval, submitting a claim, assessment, decisions, settlement recording and dashboard queries. Kafka is used for asynchronous notification events after committed claim changes. PostgreSQL remains the source of truth for claim status and financial reporting.

A modular monolith reduces deployment and transaction-management complexity while preserving clear feature boundaries. Kafka demonstrates durable asynchronous communication without requiring premature service decomposition.

## Data model

```mermaid
erDiagram
    USER ||--o{ POLICY : owns
    POLICY ||--o{ CLAIM : covers
    USER o|--o{ CLAIM : assigned_officer
    CLAIM ||--o{ CLAIM_HISTORY : records
    USER ||--o{ CLAIM_HISTORY : acts
    CLAIM ||--o{ CLAIM_MESSAGE : contains
    USER ||--o{ CLAIM_MESSAGE : sends
    CLAIM ||..o{ OUTBOX_EVENT : generates
    CLAIM ||..o{ NOTIFICATION : references
    USER ||..o{ NOTIFICATION : receives
```

Dashed relationships for outbox and notification records represent logical UUID references rather than a claim that all of those fields are enforced foreign keys.

| Entity / table | Purpose and key data |
| --- | --- |
| User / `users` | UUID, unique email, BCrypt password hash, role, market |
| Policy / `policies` | Policy number, claimant, claim type, market, currency, coverage limit, dates and active status |
| Claim / `claims` | Claim number, policy, assigned officer, status, amounts, incident date, description, timestamps, idempotency key and version |
| ClaimHistory / `claim_history` | Actor, previous/new status, remarks and timestamp |
| ClaimMessage / `claim_messages` | Sender, message and timestamp |
| OutboxEvent / `outbox_events` | Event ID, claim ID, event type, JSON payload, publication state and attempts |
| Notification / `notifications` | Unique source event ID, recipient ID, claim ID, title, message, read flag and timestamp |

Claimant ownership is derived through the policy relationship instead of storing a redundant claimant foreign key on every claim. Claim type, currency and market are captured from the policy when the claim is created. The current model does not support policy ownership transfers.

## Business rules

### Claim lifecycle

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> UNDER_REVIEW: Officer self-assignment
    UNDER_REVIEW --> UNDER_REVIEW: Update assessment
    UNDER_REVIEW --> INFO_REQUIRED: Request information
    INFO_REQUIRED --> UNDER_REVIEW: Claimant responds
    UNDER_REVIEW --> APPROVED: Approve
    UNDER_REVIEW --> REJECTED: Reject
    APPROVED --> SETTLED: Record full settlement
    REJECTED --> [*]
    SETTLED --> [*]
```

| Operation | Required state | Authorised actor | Result |
| --- | --- | --- | --- |
| Submit | Valid owned active policy | Claimant | SUBMITTED |
| Assign | SUBMITTED and unassigned | Officer in same market | UNDER_REVIEW |
| Assess | UNDER_REVIEW | Assigned officer | UNDER_REVIEW |
| Request information | UNDER_REVIEW | Assigned officer | INFO_REQUIRED |
| Respond | INFO_REQUIRED | Claim owner | UNDER_REVIEW |
| Approve | UNDER_REVIEW | Assigned officer | APPROVED |
| Reject | UNDER_REVIEW | Assigned officer | REJECTED |
| Settle | APPROVED | Assigned officer | SETTLED |

Rejected and settled claims are terminal. Managers cannot execute any lifecycle mutation. State transitions and assessment remarks are recorded in the claim history.

### Submission and monetary validation

- A claimant may submit only against an active policy they own.
- The incident date must fall within the coverage period and must not be in the future for the policy market.
- The server derives market, currency and claim type from the policy rather than trusting client-supplied financial metadata.
- Claimed amount must be positive. Initial estimated liability is the lesser of claimed amount and policy coverage limit.
- Assessment amounts must be non-negative; approved amounts must be positive. Neither may exceed the lesser of the claimed amount and policy coverage limit.
- Monetary amounts use Java `BigDecimal` and fixed-scale database decimal fields. The backend is the authoritative validator and calculator; Angular formatting and validation are for usability.
- Settlement is full settlement only, without external payment processing.
- Audit timestamps use `Instant`; incident and policy dates use `LocalDate`. Market date validation covers Malaysia and Singapore.

### Outstanding liability calculation

| Claim state | Estimated outstanding | Approved outstanding |
| --- | ---: | ---: |
| SUBMITTED | Estimated liability | 0 |
| UNDER_REVIEW | Estimated liability | 0 |
| INFO_REQUIRED | Estimated liability | 0 |
| APPROVED | 0 | Approved amount |
| REJECTED | 0 | 0 |
| SETTLED | 0 | 0 |

`Total outstanding = estimated outstanding + approved outstanding`, calculated separately by market and currency.

Example: a MYR 5,000 claim assessed and approved for MYR 4,500 contributes MYR 5,000 initially, MYR 4,500 after assessment, MYR 4,500 as approved unpaid exposure, and zero after settlement. The historical approved amount remains available after settlement.

This is a simplified operational exposure measure, not a complete actuarial reserve or statutory accounting calculation. Cross-currency consolidation is intentionally excluded.

### Management metrics

- **Open claims:** SUBMITTED, UNDER_REVIEW, INFO_REQUIRED and APPROVED.
- **Closed claims:** SETTLED and REJECTED.
- **Unassigned claims:** SUBMITTED with no assigned officer.
- **Closed claim rate:** closed claims divided by total claims, multiplied by 100 (zero when no claims exist).
- **Average settlement time:** elapsed days from submission to settlement for settled claims only; unavailable when none exist.
- **Active officer workload:** assigned claims in UNDER_REVIEW, INFO_REQUIRED or APPROVED.
- **Total assigned:** active and closed claims assigned to that officer.

Reports use direct database aggregation and are lifetime metrics, not time-windowed performance reports. Workload counts are not a complete measure of individual productivity or claim complexity.

## REST API reference

All API paths are relative to the backend base URL (`http://localhost:8080`). The Angular client uses relative paths via its development proxy. Request and response payloads use JSON, except the standard Actuator response. Authentication is required unless stated otherwise.

### Authentication and policies

| Method | Endpoint | Access / purpose |
| --- | --- | --- |
| GET | `/actuator/health` | Public health check |
| GET | `/api/auth/csrf` | Obtain CSRF cookie and token |
| GET | `/api/auth/me` | Authenticated user identity, role and market |
| GET | `/api/policies/my` | Claimant's own policies |

### Claim APIs

| Method | Endpoint | Access / purpose |
| --- | --- | --- |
| POST | `/api/claims` | Claimant; create claim, requires `Idempotency-Key` |
| GET | `/api/claims/my` | Claimant; own claims, paginated |
| GET | `/api/claims/{id}` | Authorised claim details |
| GET | `/api/claims/{id}/history` | Authorised claim history |
| GET | `/api/claims/{id}/messages` | Authorised claim communications |
| GET | `/api/staff/claims` | Officer/manager; scoped, filtered claim listing |
| POST | `/api/claims/{id}/assign` | Officer; assign claim to self |
| PATCH | `/api/claims/{id}/assessment` | Assigned officer; update estimated liability |
| POST | `/api/claims/{id}/request-info` | Assigned officer; request additional information |
| POST | `/api/claims/{id}/respond-info` | Claim owner; respond to request |
| POST | `/api/claims/{id}/approve` | Assigned officer; approve claim |
| POST | `/api/claims/{id}/reject` | Assigned officer; reject claim |
| POST | `/api/claims/{id}/settle` | Assigned officer; record full settlement |

Claim listing endpoints accept `page` (zero-based) and `size`. Staff listing additionally supports `status`, `market`, `unassignedOnly` and `assignedToMe`, subject to role and compatible filter combinations. For example:

```http
GET /api/staff/claims?unassignedOnly=true&page=0&size=10
GET /api/staff/claims?assignedToMe=true&page=0&size=10
GET /api/staff/claims?market=MY&status=SETTLED&page=0&size=10
```

The last example requires a permitted market scope. Do not combine `assignedToMe=true` with a status filter, or with `unassignedOnly=true`.

### Example submission contract

```http
POST /api/claims
Content-Type: application/json
Authorization: Basic <encoded local demo credentials>
Cookie: XSRF-TOKEN=<csrf token>
X-XSRF-TOKEN: <csrf token>
Idempotency-Key: <uuid generated for this submission>
```

```json
{
  "policyId": "11111111-1111-4111-8111-111111111111",
  "incidentDate": "2026-12-09",
  "description": "Synthetic demonstration: vehicle repair costs after a collision.",
  "claimedAmount": 5000.00
}
```

Replace the illustrative policy UUID with an actual ID from `/api/policies/my` and use an eligible incident date. The successful response contains the created claim and its UUID. The client must retain the same key and payload for retries of an uncertain submission.

Other mutation payloads:

| Operation | JSON fields |
| --- | --- |
| Assessment | `estimatedLiability`, `remarks` |
| Request information | `message` |
| Respond to information | `message` |
| Approve | `approvedAmount`, `remarks` |
| Reject | `reason` |
| Assign / settle | No business payload required |

### Dashboard APIs

| Method | Endpoint | Response |
| --- | --- | --- |
| GET | `/api/dashboard/summary` | Claim counts, status distribution, closure rate, average settlement days |
| GET | `/api/dashboard/workload` | Officer assignment and workload counts |
| GET | `/api/dashboard/liability` | Estimated, approved and total outstanding amounts by market/currency |

All three support an optional `market` parameter. Officers are restricted to their own market; managers can omit the parameter for all markets.

### Notification APIs

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | `/api/notifications/my` | Recipient's notifications, paginated |
| GET | `/api/notifications/unread-count` | Recipient's authoritative unread count |
| PATCH | `/api/notifications/{id}/read` | Mark own notification as read |

### Pagination and errors

The paginated response includes `content`, `page`, `size`, `totalElements`, `totalPages` and `last`.

| HTTP status | Meaning |
| --- | --- |
| 200 | Successful retrieval or lifecycle mutation |
| 201 | Claim created (also returned for an identical submission replay under the current contract) |
| 400 | Invalid input or incompatible filters |
| 401 | Missing or invalid authentication |
| 403 | Forbidden role, ownership, market access or CSRF validation failure |
| 404 | Missing resource; also used for notifications not owned by the caller |
| 409 | Invalid lifecycle conflict, concurrent update or reused idempotency key with a different payload |

## Security

- Spring Security authenticates users with HTTP Basic and BCrypt password verification. The frontend holds credentials in memory for the local demo and clears them at sign-out; a full page reload may require signing in again.
- Backend checks enforce role, policy/claim ownership, assigned officer identity and market scope. Client-side route guards and hidden controls are supplementary, not the security boundary.
- CSRF protection is retained. The client initialises a CSRF token and sends the corresponding `X-XSRF-TOKEN` header for modifying requests using the same-origin development proxy.
- A custom authentication error response avoids the browser's native Basic authentication prompt on failed login.
- DTO validation and server-side business rules constrain inputs. Password hashes are not exposed through the normal user identity response.
- Notifications are retrieved and updated using the authenticated recipient identity.

The development credentials and unencrypted localhost HTTP configuration are intentional demonstration choices. HTTP Basic must not be used over unencrypted remote connections. Production deployment would require HTTPS, enterprise-grade authentication/session management, secrets management, stricter data exposure controls, and appropriate operational safeguards.

## Reliability and asynchronous processing

### Claim submission idempotency

Each new submission uses a client-generated UUID in the `Idempotency-Key` header. Uniqueness is enforced for the combination of policy and key. A pessimistic policy lock serialises submissions against that policy so the service can safely check for an existing request before creating a claim.

- Same policy, key and normalised request payload: return the existing claim without another submission history or outbox event.
- Same policy and key, different payload: reject with HTTP 409.
- Different key: treated as a new submission, even if the incident description is similar.

Angular retains the request and key in component memory for uncertain retries. This does not prevent every possible duplicate incident, and the pending request is lost if the component is destroyed or the page is reloaded.

### Concurrent lifecycle updates

Claims use JPA `@Version` optimistic locking alongside transactional business rules. Competing assignment requests cannot legitimately assign the same unassigned claim to two officers. Invalid state transitions and detected optimistic-lock conflicts are rejected rather than silently accepted.

This protection does not fully detect stale browser data when requests arrive sequentially. A future expected-version or ETag/`If-Match` contract could address that distinction.

### Transactional outbox and Kafka

```mermaid
sequenceDiagram
    participant A as Angular
    participant S as Claim service
    participant P as PostgreSQL
    participant O as Outbox publisher
    participant K as Kafka
    participant N as Notification consumer
    A->>S: Lifecycle REST request
    S->>P: Save claim, history and event in one transaction
    P-->>S: Commit
    S-->>A: Successful response
    loop Scheduled publisher
        O->>P: Read pending events
        O->>K: Publish event keyed by claim ID
        K-->>O: Acknowledge publish
        O->>P: Mark published
    end
    K->>N: Deliver event
    N->>P: Insert notification if event ID absent
    A->>S: Retrieve notifications via REST
    S->>P: Read recipient notifications
    S-->>A: Notifications
```

The outbox separates claim persistence from broker availability. A failed publish leaves the event eligible for retry. The producer uses acknowledgements and idempotence, while the consumer uses a unique event ID and PostgreSQL `ON CONFLICT (event_id) DO NOTHING` to prevent duplicate notification rows and preserve existing read status on redelivery.

This design targets at-least-once delivery with idempotent notification persistence. It does not claim end-to-end exactly-once delivery, strict global event ordering or high availability. The local publisher is intended for a single application instance.

### Event contract

Events on `claim.events` include `eventId`, `eventType`, `claimId`, `claimNumber`, `recipientId`, `status`, `occurredAt` and `schemaVersion`. Events are keyed by claim ID; sensitive claim descriptions and financial assessment details are not included in the notification event payload.

| Event type | Notification recipient |
| --- | --- |
| CLAIM_SUBMITTED | Claimant |
| CLAIM_ASSIGNED | Claimant |
| INFORMATION_REQUESTED | Claimant |
| INFORMATION_PROVIDED | Assigned officer |
| CLAIM_APPROVED | Claimant |
| CLAIM_REJECTED | Claimant |
| CLAIM_SETTLED | Claimant |

Assessment-only updates are recorded in claim history without generating a lifecycle notification. Angular polls the unread count every 30 seconds and requests a refresh after notification changes. The notification list can be refreshed manually.

## Testing

### Automated backend tests

Keep the Docker infrastructure running. Stop any manually running backend instance before executing the full suite:

```powershell
cd claims-service
.\mvnw.cmd clean test
```

The test design covers claim access, submission validation and idempotency, lifecycle transitions, optimistic-lock failure handling, dashboard calculations, notification event processing, duplicate notification persistence and market-specific date handling. Review the actual test files and Maven results in the submitted revision for the executed coverage.

Surefire results are written to `claims-service/target/surefire-reports/`. From the `claims-service` directory, the following command summarises the actual XML reports:

```powershell
Get-ChildItem target/surefire-reports/TEST-*.xml | ForEach-Object {
    [xml]$report = Get-Content $_.FullName
    [PSCustomObject]@{
        Suite = $report.testsuite.name
        Tests = $report.testsuite.tests
        Failures = $report.testsuite.failures
        Errors = $report.testsuite.errors
        Skipped = $report.testsuite.skipped
    }
} | Format-Table -AutoSize
```

No final automated pass count is asserted here without the corresponding test output. The database integration test uses local infrastructure rather than an isolated production-equivalent environment.

### Frontend build

```powershell
cd claimflow-web
npm ci
npm run build
```

Run any configured frontend test script listed by `npm run` if available. A successful production build demonstrates compilation and bundling, not full browser behaviour coverage.

### Manual integration and acceptance checklist

| Scenario | Expected result | Recorded evidence / status |
| --- | --- | --- |
| Backend health | Actuator returns UP | Recorded in AI journal |
| Claimant login and valid submission | Claim created, detail and history displayed | Observed in local UI |
| CSRF integration | Valid mutation succeeds without disabling CSRF | Successful submission observed after correction |
| Officer claim queue | Only eligible unassigned claims shown | Observed in local UI |
| Officer assignments | Assigned claims shown, including closed records | Observed in local UI |
| Duplicate notification persistence | Replayed event does not create extra row | Recorded in AI journal |
| Full approve/settle workflow | Correct states, amounts and audit history | Final run not independently confirmed in this README |
| Rejection workflow | Reason visible; liability zero | Final run not independently confirmed |
| Ownership and market isolation | Unauthorised direct requests rejected | Final run not independently confirmed |
| Manager mutation restriction | Forbidden with otherwise valid authentication/CSRF | Final run not independently confirmed |
| Invalid input and missing CSRF | Rejected by server | Final run not independently confirmed |
| Idempotency replay and conflict | Same ID for identical retry; 409 on changed payload | Final run not independently confirmed |
| Competing assignment | One successful assignment; conflict for other request | Final run not independently confirmed |
| Broker outage/recovery | Claim saved; pending event eventually delivered | Final run not independently confirmed |
| Manager reports | Match database aggregation; currencies separate | Final run not independently confirmed |
| Notification read tracking | Persistent read state; updated unread count | Final run not independently confirmed |
| Regression suite and Angular build | No unexpected failures | Record actual final output before submission |

The checklist intentionally distinguishes observed development evidence from unconfirmed final regression results. Update it with the actual outcomes from the submitted revision rather than marking expected results as passes.

### Optional API smoke test

With the backend running, retrieve the current demo identity:

```powershell
curl.exe -i -u "alice@claimflow.test:Demo1234!" http://localhost:8080/api/auth/me
```

Unauthenticated access to a protected read endpoint should be rejected:

```powershell
curl.exe -i http://localhost:8080/api/claims/my
```

If `scripts/test-helpers.ps1` is present, load it from the repository root to execute authenticated mutation tests with CSRF:

```powershell
. .\scripts\test-helpers.ps1
Invoke-ClaimFlow -Email $alice -Path "/api/claims/my"
```

### Optional broker recovery demonstration

On the disposable local environment only, stop Kafka, submit a new synthetic claim and verify that its outbox event remains pending. Restart Kafka and verify the event becomes published and the notification appears.

```powershell
docker stop claimflow-kafka
# Submit a new synthetic claim using the frontend.
docker exec claimflow-postgres psql -U claimflow -d claimflow -c "SELECT event_type, published, attempts, created_at FROM outbox_events ORDER BY created_at DESC LIMIT 5;"
docker start claimflow-kafka
```

Repeat the query after the broker and publisher recover. Verify the specific claim/event rather than assuming every recent event belongs to the test. Restart Kafka even if the test fails.

## Troubleshooting

| Problem | Recommended action |
| --- | --- |
| `java` or Maven wrapper fails | Verify JDK 21, `JAVA_HOME` and PATH; run the wrapper from `claims-service/`. |
| `ng` is not recognised | Use `npm ci` and `npm start` from `claimflow-web/`; global Angular CLI is unnecessary. |
| Port already in use | Stop the existing process or container, or update related port and proxy settings consistently. |
| Database/Kafka connection failure | Check `docker compose ps` and `docker compose logs`; confirm service readiness and local configuration. |
| Demo login fails | Confirm Spring Boot started with the `dev` profile and the seeded account exists. |
| Frontend API returns 404 or connection error | Check the development proxy and backend availability on port 8080. |
| GET works but POST/PATCH returns 403 | Check role and ownership, then verify CSRF cookie and matching request header; do not disable CSRF. |
| Blank workspace | Inspect browser Console for routing/component initialisation errors; check root and nested router outlets. |
| Submitted claim absent from queue | Check its status and assigned officer; assigned claims belong in My Assignments. |
| Notification delayed | Refresh the page's data; check Kafka, consumer logs and pending outbox events. |
| Old database schema conflicts | Use a fresh disposable local database or apply a deliberate schema correction; back up existing data before destructive changes. |
| PowerShell helper not recognised | Confirm the script exists and dot-source it in the current terminal. |

Use `docker compose logs` or the application terminal to diagnose local failures. Avoid sharing authentication headers, session cookies, tokens or personal data in screenshots and logs.

## Design decisions

| Decision | Rationale / trade-off |
| --- | --- |
| Modular monolith with Kafka | Clear domain boundaries and asynchronous delivery without multiple backend deployment units. |
| Actuator instead of custom health controller | Reuse built-in health infrastructure rather than returning a hardcoded status. |
| Separate manager role | Explicit read-only cross-market oversight, rather than granting all staff the same privileges. |
| Normalised claimant ownership | Derive ownership from policy to avoid redundant inconsistent claimant references. |
| Market-scoped access | Enforce operational separation in backend queries and authorisation. |
| Hybrid concurrency control | Pessimistic locking for policy-scoped submission retries; optimistic locking for claim lifecycle updates. |
| Transactional outbox | Keep business persistence independent of immediate broker availability. |
| Idempotent notification consumer | Prevent duplicate rows and preserve existing read state on event replay. |
| Direct PostgreSQL aggregation | Avoid premature Redis/CQRS infrastructure and preserve source-of-truth financial reporting. |
| Currency-separated reporting | Avoid misleading aggregation across currencies without a defined FX valuation policy. |
| REST polling | Reuse authenticated endpoints with low implementation complexity; accept bounded normal polling latency and additional request load. |

The detailed reasoning, AI challenges and recorded verification evidence are in [AI_JOURNAL.md](AI_JOURNAL.md).

## Known limitations and future improvements

- **Market coverage:** Two demonstration markets (Malaysia and Singapore) rather than a complete six-market rollout. Further markets require configuration, seed data, date/time handling and frontend filter updates.
- **Insurance scope:** Simplified coverage checks and text-based evidence; no document upload, fraud detection, complex exclusions, deductibles, policy transfers or partial settlements.
- **Settlement:** Records completion of a simulated full settlement; no payment gateway or real fund transfer.
- **Security:** Local HTTP Basic demo authentication, in-memory credentials, no enterprise identity provider, MFA or production HTTPS configuration. Shared claim DTOs/history could be refined to separate internal assessment information from customer-visible information.
- **Schema management:** Hibernate `ddl-auto=update` for development; use versioned Flyway or Liquibase migrations for production.
- **Idempotency:** In-memory pending submissions do not survive page reload, component destruction or browser restart; server-side reconciliation would improve recovery.
- **Concurrency:** No client-supplied expected version/ETag; sequential updates based on stale browser data may still occur.
- **Kafka:** Single local broker and publisher instance, no production-grade replication, distributed publisher coordination or dead-letter/replay workflow. Retry and ordering guarantees require additional engineering for multi-instance operation.
- **Notifications:** Polling is eventually consistent; no real-time push transport, bulk mark-as-read, external email/SMS or manager-specific events.
- **Financial reporting:** Operational outstanding liability only, grouped by market/currency. No consolidated FX conversion, accounting reconciliation or actuarial reserves.
- **Dashboard consistency:** Independently requested dashboard sections may reflect slightly different database states during concurrent updates; no dated reporting snapshots or historical performance windows.
- **Testing:** Final results must be taken from actual execution. Manual browser testing and local database integration are not a substitute for comprehensive automated browser tests, isolated Testcontainers tests or production load/security testing.
- **Deployment:** Local development only. No public application hosting or production service-level guarantees.

## AI-assisted development

AI assistance was used for requirement decomposition, architecture proposals, code generation, debugging and testing guidance. The working journal documents recorded prompts, accepted suggestions, challenges, overrides, reasoning and verification evidence. It also distinguishes proposed tests from observed outcomes.

See [AI_JOURNAL.md](AI_JOURNAL.md) for the development decision history. The Git commit history complements the journal by recording implementation changes across the project phases.

## Local-use notice

ClaimFlow is an independent demonstration application using fictional data. It is not a production system, does not use real customer records, and is not intended for public application hosting. Development credentials must remain restricted to this local environment.
