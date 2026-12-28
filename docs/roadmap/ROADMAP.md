# Numou Manufacture Roadmap

**Current status:** M1 domain foundation started. A first slice of pure-domain source and unit tests exists; no successful clean build, CI run, source migration, publication or production readiness is implied.

## M0 — Ownership and architecture baseline
- [x] Establish canonical repository and mission.
- [x] Define ownership and explicit non-ownership.
- [x] Define bounded contexts, integration boundaries and extension policy.
- [x] Register the capability in the Numou catalog and Domain Capability Matrix.
- [ ] Audit manufacturing-related source in the legacy Numou monorepo and Supply Chain repository; produce source-to-target inventory before any transfer/deletion.

## M1 — Pure domain foundation
- [ ] Verify shared Maven parent and BOM coordinates in a clean environment.
- [x] Establish root reactor and domain/application/SPI/adapter module boundaries.
- [x] Implement typed manufacturing-order ID and routing-revision reference.
- [x] Implement exact decimal quantity value object with explicit unit code.
- [x] Implement initial manufacturing-order lifecycle aggregate with guarded transitions.
- [x] Implement immutable routing revision snapshots and validated operation sequence.
- [x] Implement initial operation execution lifecycle (setup/run/pause/resume/complete/cancel).
- [x] Implement immutable production quantity/time reports for good output, scrap and rework.
- [ ] Add report correction chain validation and order/operation reconciliation.
- [x] Implement immutable many-to-many lot genealogy records supporting split/merge transformations.
- [ ] Add explicit rework lineage and genealogy traversal/query contracts.
- [ ] Add architecture tests proving domain purity and dependency direction.
- [ ] Add cross-report reconciliation, genealogy integrity and tenant-isolation tests.
- [ ] Run domain tests and full Maven reactor in a clean checkout; record evidence.

## M2 — Material execution and production control
- [x] Initial material requirement, issue, consumption and return fact models with explicit idempotency keys and external movement references.\n- [x] Planned-versus-actual material variance calculation with explicit direction.\n- [x] Add Supply Chain reservation outbound port and application orchestration carrying an idempotency key (downstream adapter must deduplicate retries).\n- [x] Add deterministic issue-level reconciliation for issued, consumed, returned and unaccounted quantities, including over-accounting and tenant/order/source validation.\n- [ ] Enforce durable idempotency at application/persistence boundary and add duplicate-delivery/concurrency tests.\n- [ ] Reconcile cumulative returns against issue quantities and consumption against issue/return balances.
- [ ] Reservation/availability integration with Supply Chain public contracts (Manufacture emits requests; Supply Chain remains reservation authority).
- [ ] Dispatch and scheduling policy SPI; no premature optimizer dependency.
- [ ] Downtime, setup, labor and machine-time facts.

## M3 — Manufacturing quality and traceability
- [ ] Inspection plans/results, nonconformance, disposition and rework authorization.
- [ ] Genealogy query and traceability/recall contract tests.
- [ ] Evidence/document references and revision pinning.

## M4 — Adapters and runtime
- [ ] Persistence adapter and schema migration strategy.
- [ ] Outbox/inbox and event contract implementation.
- [ ] REST/API and client contracts where required.
- [ ] Quarkus 4.x runtime integration only after confirming Numou parent/BOM-managed versions and supported platform constraints.
- [ ] Tenant isolation, authorization, idempotency and audit integration tests.

## M5 — Domain profiles and operational extensions
- [ ] Discrete, batch/process, continuous, repetitive and mixed-mode profile tests.
- [ ] Food, electronics, textile, automotive and pharmaceutical examples as optional extension packages.
- [ ] Machine/IoT connectivity through adapters; no vendor protocol in domain.
- [ ] OEE and performance projections from source facts.
- [ ] Costing/Finance and maintenance/Asset integration contract tests.

## Release gates
A milestone is complete only with source, tests, reproducible build, CI evidence and documented compatibility. Repository existence and documentation are not implementation evidence. Do not delete legacy manufacturing source until parity, independent builds, publication and consumer migration are accepted.
