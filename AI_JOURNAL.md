# ClaimFlow – AI Working Journal

> Source: my original ClaimFlow Word working journal. This Markdown version preserves the recorded interactions, decisions and verification status at the time of each entry. Screenshot evidence is transcribed below; pending tests are not treated as passed.

## Session 1: Requirement Analysis and Architecture Planning

### Objective

Understand the take-home assessment requirements and identify a suitable technical solution.

### AI Interaction

I asked ChatGPT to analyse the assessment document, explain the business requirements and propose a system architecture.

### AI Recommendations

- Angular for frontend development.
- Java Spring Boot for backend development.
- PostgreSQL for relational data storage.
- Apache Kafka for asynchronous claim events.
- Docker Compose for local infrastructure.
- Modular monolithic architecture instead of multiple microservices.

### My Evaluation

The proposed architecture appears suitable for the assessment's limited development duration. However, the architectural trade-offs and the necessity of individual technologies should be evaluated before implementation.

### Verification

Architecture planning only. Implementation and testing have not yet been completed.

### Follow-up challenge (recorded prompt)

> You recommended a modular monolithic architecture with Kafka for ClaimFlow.
> However, if all business modules operate within the same Spring Boot application, why do we still need Kafka? Would Spring's internal application events be sufficient?
> Compare the following approaches:
> 1. Modular monolith without Kafka.
> 2. Modular monolith with Kafka.
> 3. Independent microservices with Kafka.
> Evaluate development complexity, reliability, scalability, maintainability and suitability for the five-hour assessment.
> Challenge your original recommendation and explain whether Kafka introduces unnecessary complexity in this particular system.

## Session 2 – Backend Package Structure and Health Monitoring

### Initial AI Recommendation

AI recommended organising the Spring Boot application using package-by-feature architecture, including a separate health package containing a custom HealthController.

### My Challenge

I questioned why a separate health package was necessary and whether it introduced unnecessary implementation effort.

### AI Re-evaluation

AI explained that the proposed custom health endpoint only returned a hardcoded UP response and did not independently verify database connectivity.

Spring Boot Actuator was identified as an alternative that provides built-in health monitoring.

### Final Decision

Use Spring Boot Actuator instead of implementing a custom HealthController.

### Justification

- Avoid unnecessary custom code.
- Utilise existing Spring Boot capabilities.
- Improve maintainability.
- Support database health monitoring.
- Prioritise core insurance business functionality.

### Changes

- Remove the unnecessary health package.
- Add Spring Boot Actuator dependency.
- Configure health endpoint exposure.
- Configure security access for the health endpoint.

### Verification

**Recorded evidence (Word journal, p. 4):** The health endpoint screenshot returned `{"groups":["liveness","readiness"],"status":"UP"}`. This confirms the reported health status at that time, not independent Kafka availability.

### Limitation

Kafka availability requires separate verification or a custom health indicator.

## Architecture Decision: Retaining the Manager Role

### Initial AI Recommendation

AI initially proposed three user roles: CLAIMANT, OFFICER and MANAGER.

### My Challenge

I questioned whether a separate manager role was necessary and whether it would introduce unnecessary development complexity given the assessment's time constraint.

### AI Re-evaluation

AI recommended removing the manager role and consolidating management reporting within the officer portal to simplify authorisation and testing.

### My Override and Final Decision

After considering the benefits and trade-offs, I decided to retain the MANAGER role.

### Justification

- Provides clearer separation of operational and managerial responsibilities.
- Supports more granular role-based access control.
- Addresses the management visibility requirements identified in the assessment.
- Allows sensitive financial reporting to be restricted to authorised management users.
- Improves future extensibility without requiring substantial changes to the existing domain model.

### Scope Control

To remain within the assessment's time constraint, the manager role will primarily focus on read-only reporting, workload monitoring, team performance and outstanding liability exposure.

Advanced managerial workflows, such as multi-level approval and claim reassignment, will remain outside the MVP scope.

### Trade-off

Retaining the manager role introduces additional authorisation rules and testing requirements, but these are considered manageable by reusing existing backend reporting services.

### Verification

Pending implementation and testing.

## Architecture Decision: Balancing Data Integrity and Query Performance

### Initial AI Recommendation

AI initially proposed storing claimant ownership in both the Claim and Policy entities. After I challenged the potential data redundancy, AI recommended removing the direct claimant relationship from Claim.

### My Further Challenge

I questioned whether the normalised approach would introduce query performance issues as the database grows, particularly because retrieving claims by claimant requires an additional database join.

I also requested a comparison between the potential consequences of performance degradation in Approach A and data inconsistency in Approach B.

### AI Re-evaluation

The normalised approach may introduce additional query overhead. However, PostgreSQL indexing, query optimisation and pagination can mitigate this risk.

The denormalised approach may improve certain ownership queries but introduces additional consistency requirements and potential risks involving incorrect claim ownership, unauthorised information access and inaccurate financial processing.

### Proposed Final Decision

Adopt Approach A with appropriate database indexes and paginated queries, subject to implementation and verification.

### Justification

For an insurance claims management system, data integrity and correct ownership are critical. Performance degradation is generally easier to measure and mitigate than ownership inconsistencies that could result in financial, security or regulatory consequences.

Denormalisation should only be introduced when actual performance measurements demonstrate a need and appropriate database consistency controls can be implemented.

### Trade-off

Accept the potential overhead of an additional database join in exchange for improved data consistency and simplified ownership management.

### Verification

Database indexing and query performance testing are pending. No performance improvement has been claimed without measurements.

**Recorded context (Word journal, p. 7):** Screenshot lists demonstration claimant accounts for Malaysia and Singapore, officer accounts for both markets, and a manager account. It is an account reference, not proof of authorisation tests. The shared demo password is omitted from this journal.

## Architecture Decision: Market-Based Authorisation

### Initial AI Recommendation

AI proposed role-based authorisation using Spring Security to distinguish between claimants, officers and managers.

### My Challenge

I identified that role-based authorisation alone does not restrict access to claims belonging to different markets.

Since ClaimFlow operates across multiple markets, I questioned whether officers should only be permitted to process claims within their assigned market while managers retain cross-market reporting access.

I also requested an implementation approach that would not introduce excessive complexity given the assessment's time constraint.

### AI Re-evaluation

Role-based access control alone is insufficient to enforce resource-level access restrictions. An authenticated officer could potentially access or process claims belonging to another market unless additional validation is implemented.

### Revised Recommendation

- Combine role-based authorisation with market-based attribute validation.
- Restrict officers to claims within their assigned market.
- Restrict claim modification to the assigned officer.
- Provide managers with cross-market, read-only oversight.
- Centralise access validation in ClaimAccessService.
- Filter market-specific claim queries directly in PostgreSQL.
- Introduce a composite index on market and status.

### Justification

This approach improves access control, protects sensitive insurance information and reduces duplicated authorisation logic while maintaining a manageable implementation scope.

### Trade-offs

The implementation assumes each officer belongs to one market and managers have cross-market oversight. More complex multi-market permissions and configurable access policies remain outside the MVP scope.

### Verification

Pending implementation and automated access control testing. Query performance has not yet been benchmarked.

## Architecture Decision: Idempotent Claim Submission

### Initial AI Recommendation

AI proposed generating a unique UUID-based claim number for every claim submission.

### My Challenge

I questioned whether repeated POST requests caused by accidental double-clicks or network timeouts could create duplicate claims and inflate outstanding liability reporting.

I requested a comparison between frontend button disabling, backend duplicate detection and idempotency keys, considering data integrity, reliability and implementation complexity.

### AI Re-evaluation

Unique claim identifiers prevent identifier collisions but do not prevent duplicate submissions.

Frontend button disabling improves usability but cannot guarantee backend data integrity. Content-based duplicate detection may incorrectly reject legitimate claims and requires more complex business rules.

Idempotency keys provide a reliable mechanism for identifying repeated requests belonging to the same logical submission.

### Proposed Decision

Implement backend idempotency keys combined with frontend button disabling.

Use a database unique constraint scoped to the associated policy and pessimistic locking during claim submission to handle concurrent requests.

### Justification

- Prevents duplicate claims caused by repeated requests.
- Protects outstanding liability calculations.
- Prevents duplicate initial audit history records.
- Supports reliable network retries.
- Maintains the existing normalised database design.
- Avoids unnecessary infrastructure and complex duplicate-detection algorithms.

### Trade-offs and Limitations

Concurrent submissions against the same policy are briefly serialised. Idempotency does not detect duplicate incidents submitted using different keys.

Advanced insurance fraud detection remains outside the MVP scope.

### Verification

- Original claim submission: Not recorded in source journal
- Repeated request with identical key: Not recorded in source journal
- Same key with different request data: Not recorded in source journal
- Concurrent submission testing: Not recorded in source journal
- Database uniqueness verification: Not recorded in source journal

## Architecture Decision: Hybrid Concurrency Control Strategy

### Initial AI Recommendation

AI proposed pessimistic locking on insurance policies during idempotent claim creation in Phase 5 and optimistic locking using JPA's @Version annotation during claim lifecycle operations in Phase 6.

### My Challenge

I questioned why two different locking strategies were implemented within the same system and whether this introduced unnecessary complexity.

I requested a comparison of optimistic locking, pessimistic locking and atomic conditional database updates in terms of data integrity, performance, scalability and implementation complexity.

### AI Re-evaluation

The two phases address different concurrency problems. Claim creation involves a potentially nonexistent claim record, while lifecycle operations modify an existing versioned claim.

Pessimistic locking serialises claim submissions associated with the same policy. Optimistic locking detects conflicting updates without explicitly locking the claim during its initial retrieval.

Atomic conditional updates provide an alternative for high-contention operations but require additional handling of business validation, entity versioning and audit history.

### Recommended Decision

Retain the hybrid concurrency control strategy for the MVP:

- Pessimistic locking and database uniqueness constraints for idempotent claim creation.
- Optimistic locking for claim assignment and lifecycle updates.
- HTTP 409 responses for conflicting operations.
- Atomic conditional updates as a potential future optimisation.

### Justification

The hybrid approach addresses different concurrency requirements while maintaining data integrity and limiting implementation complexity within the assessment's time constraint.

### Trade-offs and Limitations

Policy-level pessimistic locking serialises independent submissions against the same policy. Optimistic locking may introduce failed transactions under high contention and does not automatically detect stale frontend data across separate requests.

Atomic insertion and conditional updates may provide better scalability for selected operations, but their performance benefits have not been benchmarked.

### Verification

Add another officer within the Malaysian market to support concurrent assignment testing. Record actual test outcomes after verification.

## Architecture Decision: Kafka Delivery Guarantees and Consumer Idempotence

### Initial AI Recommendation

AI proposed enabling Kafka producer idempotence while also enforcing a unique business event ID in the notification database using PostgreSQL's ON CONFLICT DO NOTHING operation.

### My Challenge

I questioned why consumer idempotence was necessary when Kafka already supported idempotent producers.

I requested an explanation of at-most-once, at-least-once and exactly-once processing and an evaluation of the actual delivery guarantees provided by ClaimFlow.

### AI Re-evaluation

Kafka producer idempotence prevents certain duplicate records caused by producer-level retries. However, it does not guarantee end-to-end exactly-once processing.

Duplicate business events can still occur when the outbox publisher crashes after publishing an event but before updating its publication status. Consumers may also receive the same Kafka record again if notification persistence succeeds but the consumer offset has not been committed.

Consumer idempotence is therefore necessary to prevent duplicate notification records.

### Recommended Decision

Retain both Kafka producer idempotence and consumer-side idempotence.

ClaimFlow targets at-least-once event delivery with effectively-once notification persistence using stable business event IDs, database uniqueness constraints and atomic conditional insertion.

### Justification

- Supports reliable event retries.
- Prevents duplicate notification records.
- Handles application-level event republication.
- Protects against consumer redelivery.
- Maintains data integrity without requiring distributed transaction coordination.
- Limits implementation complexity within the assessment's time constraint.

### Trade-offs and Limitations

ClaimFlow does not guarantee end-to-end exactly-once delivery. The current implementation uses a single Kafka broker, a simplified scheduled outbox publisher and no dead-letter topic.

Reliability depends on infrastructure durability, event retention, correct transaction handling and eventual recovery.

### Verification

Republish an existing outbox event using its original event ID and verify that the notification database still contains exactly one record for that event.

Actual test result:

**Recorded evidence (Word journal, p. 13):** The PostgreSQL screenshot shows two successful `UPDATE 1` results when resetting the same published outbox event for republication, followed by `SELECT COUNT(*) FROM notifications WHERE event_id = ...` returning `1`. This supports duplicate prevention for that event; it does not establish end-to-end exactly-once delivery.

## Architecture Decision: Dashboard Reporting and Scalability

### Initial AI Recommendation

AI proposed using live PostgreSQL aggregate queries to calculate claim statistics, officer workload, operational performance and outstanding financial liability.

### My Challenge

I questioned whether executing analytical queries against the transactional database could negatively affect claim submission and settlement performance as ClaimFlow expands across multiple insurance markets and accumulates millions of claim records.

Since Kafka was already implemented, I requested a comparison between direct database aggregation, cached dashboard results and event-driven reporting read models.

### AI Re-evaluation

Direct PostgreSQL aggregation provides reporting based on committed claim records and introduces minimal architectural complexity. However, frequent aggregate queries may compete with transactional operations for database resources as the workload increases.

Caching can reduce repeated queries and improve response times but introduces data freshness, cache invalidation and authorisation concerns.

An event-driven reporting read model can provide greater scalability by maintaining pre-calculated statistics. However, it introduces eventual consistency, event ordering, duplicate processing, data backfilling and financial reconciliation requirements.

The evaluation also identified that the existing Kafka notification event contract lacks the financial information required for reporting. Furthermore, assessment updates that do not change claim status currently do not generate Kafka events.

### Recommended Decision

Retain direct PostgreSQL aggregation for the current MVP.

Use existing database indexes, efficient SQL aggregate queries, market-based authorisation and controlled dashboard refresh frequency.

Consider selective caching, read replicas or Kafka-based reporting read models only when performance measurements and business requirements justify the additional complexity.

### Justification

- Maintains financial reporting directly against the authoritative data source.
- Avoids unnecessary eventual consistency and cache invalidation issues.
- Preserves the existing market-based authorisation model.
- Reduces implementation and maintenance complexity.
- Prioritises completion of core assessment requirements.
- Provides a clear future scalability roadmap.

### Trade-offs and Limitations

Analytical and transactional operations currently share the same PostgreSQL database. Reporting performance may deteriorate as claim volumes and concurrent dashboard usage increase.

Separate dashboard endpoints may also represent slightly different database snapshots.

The proposed scalability benefits of alternative architectures have not been benchmarked.

### Verification

Use PostgreSQL EXPLAIN ANALYZE to examine aggregate query execution and compare dashboard results with authoritative claim records. Record actual measurements separately after testing.

## Verification follow-up

The original journal ends with dashboard reporting and scalability. Later implementation, frontend debugging, and regression test results are not included in the source journal and have not been added as completed entries. Update the journal with actual outcomes and any further AI interactions before submission. In particular, retain the distinction between proposed decisions, verified outcomes and unmeasured performance claims.
