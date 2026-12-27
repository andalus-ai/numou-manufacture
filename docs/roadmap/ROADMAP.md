# Numou Manufacture Roadmap

**Current status:** Architecture baseline only. No source migration, build, CI, publication or production readiness is implied.

## M0 — Ownership and architecture baseline
- [x] Establish canonical repository and mission.
- [x] Define ownership and explicit non-ownership.
- [x] Define bounded contexts, integration boundaries and extension policy.
- [ ] Reconcile Core capability catalog and Domain Capability Matrix.
- [ ] Audit manufacturing-related source in the legacy Numou monorepo and Supply Chain repository; produce source-to-target inventory before any transfer/deletion.

## M1 — Pure domain foundation
- [ ] Verify shared Maven parent and BOM coordinates in a clean environment.
- [ ] Establish root reactor and domain/application/SPI/adapter module boundaries.
- [ ] Implement strongly typed IDs and quantity/UoM value objects with precision tests.
- [ ] Implement revisioned manufacturing definition/routing and manufacturing-order aggregate.
- [ ] Implement operation execution lifecycle and production reporting facts.
- [ ] Implement genealogy model for lot/serial split, merge and rework.
- [ ] Add architecture tests proving domain purity and dependency direction.

## M2 — Material execution and production control
- [ ] Material requirements, issue/return/consumption records and idempotency.
- [ ] Reservation/availability integration with Supply Chain public contracts.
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
