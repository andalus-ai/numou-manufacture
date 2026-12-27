# Manufacturing Integration Boundaries

## Capability map

| Capability | Contract consumed or published | Boundary guard |
|---|---|---|
| Product | Product, SKU, variant and specification IDs/revisions | No local master Product aggregate |
| Supply Chain | Availability/reservation, issue, return and stock movement references | Supply Chain alone mutates stock ledger |
| Commerce | Demand and sales-order references | Commerce owns customer order and promise |
| Project | Project/WBS/task references | Manufacture does not become a general project manager |
| Workforce | Worker, skill/qualification and availability references | No duplicate employee/person registry |
| Asset | Equipment/asset identity and lifecycle references | Work-center capabilities are Manufacture-owned; asset lifecycle is not |
| Document | Controlled document/version references | No document binary/version store |
| Finance | Cost facts/actual consumption and time inputs through approved contracts | Finance alone owns accounting/cost recognition |
| Logistics | Finished-output availability and shipment handoff references | Logistics owns shipment lifecycle |
| Numou Core | Tenant context, shared IDs, event envelope, observability and security integration | No business-domain dependency on runtime implementation |

## Command/event examples (illustrative contract vocabulary)
Commands: PlanManufacturingOrder, ReleaseManufacturingOrder, StartOperation, PauseOperation, CompleteOperation, RecordMaterialConsumption, RecordMaterialReturn, RecordProductionOutput, RecordScrap, RecordInspectionResult, RaiseNonconformance, DispositionNonconformance and LinkGenealogy.

Events: manufacture.order.planned.v1, manufacture.order.released.v1, manufacture.operation.started.v1, manufacture.operation.completed.v1, manufacture.material.consumed.v1, manufacture.output.recorded.v1, manufacture.nonconformance.raised.v1 and manufacture.genealogy.linked.v1.

Names are design examples, not implemented APIs. Public schemas require compatibility review, ownership, tenant/context metadata and contract tests before publication.

## Cross-capability consistency
Do not attempt a distributed ACID transaction across Manufacture, Supply Chain, Workforce, Asset and Finance. Use explicit reservations/leases, idempotent commands, durable events and compensating actions. Record the source reference and revision for every accepted external fact. Reconciliation must detect missing/duplicate issue, output, labor and genealogy records.

## Extension strategy
Industry profiles may contribute optional operation types, validation rules, quality plans, regulatory evidence requirements and terminology. They must not alter the meaning of core lifecycle states or take over generic aggregates. Examples include food/batch production, electronics assembly, textile processing, pharmaceutical batch records and automotive line operations. Profiles are versioned and explicitly selected by tenant/site/product/process.
