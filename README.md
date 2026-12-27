# Numou Manufacture

Numou Manufacture is the industry-neutral manufacturing capability for the Numou ecosystem. It owns manufacturing planning, execution, production genealogy, process evidence and manufacturing quality outcomes while composing with Product, Supply Chain, Project, Workforce, Asset, Document and Finance through explicit public contracts.

**Status:** M1 domain foundation and the first M2 material-execution slice are in progress. Initial pure-domain models and unit tests cover order/routing/operation execution, production reporting, genealogy, material requirements, issue/consumption/return facts and planned-versus-actual material variance. Build/CI evidence and advanced cross-record invariants remain outstanding.

## Mission

Provide reusable manufacturing domain capabilities for discrete, process, batch, continuous, repetitive, engineer-to-order, make-to-stock, make-to-order, configure-to-order and mixed-mode operations. Industry applications compose these capabilities and add their own policies without forking the manufacturing core.

## Start here

- [Contributor and agent guidance](AGENTS.md)
- [Manufacturing capability contract](docs/MANUFACTURE-CAPABILITY-CONTRACT.md)
- [Domain model and bounded contexts](docs/architecture/DOMAIN-MODEL.md)
- [Capability boundaries and integrations](docs/architecture/INTEGRATION-BOUNDARIES.md)
- [Roadmap and milestone acceptance](docs/roadmap/ROADMAP.md)
- [ADR-001: Manufacturing capability ownership](docs/adr/ADR-001-manufacturing-capability-ownership.md)

## Initial module topology

```text
numou-manufacture/
├── manufacture-domain/       # Pure Java manufacturing invariants and aggregates
├── manufacture-application/  # Use cases, orchestration and application ports
├── manufacture-spi/          # Public persistence/integration port contracts
└── manufacture-adapter/      # Infrastructure adapters; framework-specific code stays here
```

The first implementation milestone establishes domain foundations and architecture tests before adding persistence, REST, messaging or a Quarkus runtime. The shared Maven parent is `tech.kayys.numou:numou-parent`; verify its availability in a clean checkout before treating this repository as independently reproducible.

## Core ownership

Manufacture owns production intent and execution: manufacturing orders, routings/operations, work centers, production scheduling semantics, material consumption requirements, production reporting, genealogy/traceability, nonconformance and manufacturing quality disposition.

It does **not** own:
- Product identity, variants, specifications or SKU master data — Product.
- Stock ledger, warehouse, inventory reservations, procurement and supplier operational relationships — Supply Chain.
- Generic project/portfolio/task lifecycle — Project.
- Worker/person identity, employment, skills master or payroll — Identity / Workforce / Finance.
- Generic asset identity and enterprise asset lifecycle — Asset; Manufacture owns work-center capability and production-specific equipment qualification/availability requirements.
- Document binary/version storage — Document.
- Financial ledger, costing policy authority, payment, AP/AR or settlement — Finance. Manufacture publishes actual consumption/output/labor/machine facts and cost-allocation inputs.
- Shipment, carrier and delivery lifecycle — Logistics.

## Implemented domain baseline

- `Quantity`: exact `BigDecimal` arithmetic with explicit unit code; implicit cross-unit arithmetic is rejected.
- `ManufacturingOrderId` and `RoutingRevisionRef`: validated opaque references.
- `ManufacturingOrder`: draft → released → in-progress → completed lifecycle, guarded cancellation, time ordering, revision pinning and good-output validation.
- `RoutingDefinitionRevision` and `OperationDefinition`: immutable, sequence-ordered routing snapshots with unique operation sequence/code validation.
- `OperationExecution`: queued/setup/running/paused/completed/cancelled lifecycle, pinned routing revision, and guarded timestamp ordering.
- `ProductionReport`: immutable good/scrap/rework quantities, labor/machine durations and explicit supersession reference for corrections.
- `GenealogyRecord`: immutable many-to-many input/output lot links supporting merge and split transformations, with explicit quantities and process provenance.\n- `MaterialRequirement`, `MaterialIssue`, `MaterialConsumption` and `MaterialReturn`: immutable planned/actual material facts linked to opaque Supply Chain movement references; they do not reserve or mutate stock.\n- `MaterialVariance`: planned-versus-actual comparison with explicit over/under/on-plan direction and non-negative magnitude.
- JUnit tests cover order and operation lifecycles, routing immutability, production-report validation/correction references, genealogy split/merge structure, material fact validation and variance direction, unit safety and exact decimal arithmetic.

These are initial primitives, not a complete manufacturing domain or a production-ready release.

## Design principles

- Keep domain code framework-neutral and free of Quarkus, Jakarta, Hibernate, Mutiny, Jackson, brokers and provider SDKs.
- Reference external capabilities by stable IDs and versioned contracts; never reuse their persistence entities.
- Make tenant and actor context explicit at application boundaries, not as accidental domain coupling.
- Preserve lot/serial genealogy, unit-of-measure precision, revision snapshots and event ordering. Genealogy references are opaque: Product/Supply Chain remain authoritative for lot identity and stock movements.
- Support modular monolith and distributed deployments with the same domain/application contracts.
- Treat industry, jurisdiction, safety, quality and regulatory policies as explicit, versioned profiles.
- Never claim production readiness from repository creation or architecture documentation alone.

## Build

The root Maven project aggregates the capability modules and inherits the Numou parent. Verify parent/BOM availability and run the module reactor in a clean checkout before treating the build as independently reproducible.
