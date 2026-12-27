# Numou Manufacture Capability Contract

**Status:** Initial architecture baseline. Contracts below describe intended ownership; they are not a claim of implemented behavior.

## Purpose
Manufacturing transforms controlled inputs into outputs through defined processes, operations, resources and quality controls. Manufacture owns the business facts and invariants of that transformation.

## Owned capabilities
1. **Manufacturing definition references** — revision-pinned manufacturing definitions, routing/operation sequences, production instructions and effective periods. Product remains authoritative for product identity and product specifications.
2. **Production order lifecycle** — planned/released/started/paused/completed/closed/cancelled manufacturing orders, quantities, priorities, due dates and controlled change.
3. **Production planning and dispatch** — capacity requirements, operation sequencing, dispatch lists and finite/infinite scheduling policies. Workforce owns worker schedules; Asset/Supply Chain own their respective availability facts.
4. **Work-center execution** — production work centers, capability declarations, operation assignments, setup/run/teardown reporting and downtime reason facts. Generic physical asset identity remains Asset-owned.
5. **Material execution** — reservation requests, material issue/return/consumption, lot/serial input references and variance facts. Supply Chain remains authoritative for stock balances and reservation decisions.
6. **Production reporting** — good quantity, scrap, rework, yield, cycle time, labor/machine time and operation completion facts.
7. **Genealogy and traceability** — input-to-output lot/serial relationships, transformation records, revision snapshots and recall-query contracts.
8. **Manufacturing quality** — in-process/final inspection plans and results, nonconformance, deviation, rework, disposition and release evidence. Generic enterprise quality governance may be integrated, not duplicated.
9. **Manufacturing performance facts** — OEE component facts, throughput, yield, scrap, schedule adherence and bottleneck observations. Analytics owns cross-domain BI/reporting execution.

## Explicit non-ownership

| Concern | Owner | Manufacture relationship |
|---|---|---|
| Product, variant, SKU, specification | Product | Consume IDs and revisioned product facts |
| Stock ledger, warehouse, reservation authority, procurement | Supply Chain | Request/record material issue and return against Supply Chain contracts |
| Sales order and customer promise | Commerce | Consume authorized demand/order references |
| Generic project, tasks and portfolio | Project | Link orders to projects when configured |
| Worker identity, employment, skills master, attendance | Identity / Workforce | Consume worker/qualification and availability references |
| Generic equipment/asset identity and lifecycle | Asset | Reference asset IDs; own production work-center capability and execution facts |
| Documents and immutable file versions | Document | Reference controlled work instructions, certificates and evidence |
| Ledger, accounting, financial cost recognition | Finance | Publish actual quantity/time/variance facts; never post directly to ledger |
| Shipment and delivery | Logistics | Publish completed output availability; do not own outbound shipment |
| Workflow engine/runtime | Numou Core / Gamelan | Integrate through stable workflow contracts; keep domain transitions authoritative |

## Integration contract principles
- In-process calls use public application ports; cross-process calls use versioned APIs/events.
- Commands carry tenant, actor, correlation, idempotency and expected revision where applicable.
- Events carry event ID, schema version, aggregate ID, tenant ID, occurred-at, correlation/causation IDs and source revision.
- Consumers are idempotent. Outbox/inbox is required when reliable delivery is part of the contract.
- Never infer authorization from a tenant ID or resource ID; enforce policy at the application boundary.
- External identifiers are opaque references; no foreign aggregate object graphs or shared persistence.
- All quantity-bearing contracts identify UoM and precision. Conversion uses an explicit, versioned conversion rule.
- Corrections are append-only/revisioned where auditability or genealogy requires them; do not silently rewrite closed production facts.

## First release boundary
The first implementation should focus on pure-domain foundations: identifiers, quantity/UoM contracts, manufacturing definition revisions, production order lifecycle, operation execution and genealogy links. Persistence, APIs, scheduling optimization, machine connectivity and advanced quality integrations follow only after these invariants are tested.
