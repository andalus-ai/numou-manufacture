# Manufacturing Domain Model

## Bounded contexts

| Context | Responsibility | Candidate aggregates (subject to invariant tests) |
|---|---|---|
| Manufacturing Definition | Revisioned process/routing and operation definitions | ManufacturingDefinition, RoutingRevision |
| Production Control | Order lifecycle, release and execution coordination | ManufacturingOrder |
| Resource Execution | Work-center capabilities, dispatch, setup/run/teardown, downtime facts | WorkCenter, OperationExecution |
| Material Execution | Input requirements and actual issue/consumption/return facts; Supply Chain remains stock/reservation authority | MaterialRequirement, MaterialIssue, MaterialConsumption, MaterialReturn, MaterialVariance |
| Production Reporting | Good output, scrap, rework, time and quantity facts | ProductionReport |
| Genealogy | Input/output lineage and traceability | GenealogyRecord / TraceabilityLink |
| Manufacturing Quality | Inspection, nonconformance, disposition and rework authorization | Inspection, Nonconformance |

These are bounded-context candidates, not a mandate to create one aggregate or Maven module per row. Aggregate boundaries must follow consistency invariants and concurrency behavior, not nouns or CRUD screens.

## Manufacturing modes
Support modes through policies and definition strategies rather than one universal process enum:
- Discrete and assembly
- Batch and lot-based process
- Continuous process
- Repetitive/flow production
- Engineer-to-order (ETO)
- Make-to-stock (MTS)
- Make-to-order (MTO)
- Configure-to-order (CTO)
- Mixed-mode production

Industry extensions may define additional process semantics while reusing stable core contracts.

## Key modeling decisions
- A manufacturing order pins the exact manufacturing-definition revision and relevant product/specification revision used at release.
- A routing is an ordered or dependency-constrained set of operations; do not assume every process is a simple linear list.
- Operations may have predecessor constraints, alternate resources, parallel branches, setup/run/teardown phases and explicit rework loops.
- Planned quantity, issued quantity, consumed quantity, returned quantity, good output, scrap and rework are distinct measures.
- Every quantity is paired with a UoM and defined precision/rounding policy. Avoid double/binary floating point.
- Lot/serial genealogy is many-to-many: multiple inputs may produce multiple outputs, with split/merge/rework and transformation evidence. Each transformation record stores opaque lot references and explicit quantities; input and output units may differ because process conversion is valid. Lot identity and stock balance remain external authorities.
- Work center is a manufacturing resource/capability abstraction, not a duplicate enterprise Asset.
- Production reports are immutable facts; a correction is a new report that references the superseded report. A report captures good, scrap and rework quantities in one output unit plus labor and machine durations. A production report is not itself a stock movement or accounting posting.
- OEE is a derived metric from availability, performance and quality facts; do not store one opaque OEE number as the source of truth.
- Quality disposition (accept, reject, rework, conditional release, quarantine) is explicit and evidence-backed. Legal/regulatory release remains subject to configured competent authority.

## Lifecycle direction
Manufacturing order target lifecycle:
DRAFT → PLANNED → RELEASED → IN_PROGRESS ↔ PAUSED → COMPLETED → CLOSED

Cancellation is permitted only through guarded transitions and must retain reason, actor and audit context. Reopening a completed/closed order is not a generic status toggle; use a correction/revision workflow with explicit authorization.

Operation execution has its own lifecycle and must not be conflated with the order lifecycle. The initial domain implementation supports QUEUED → SETUP → RUNNING ↔ PAUSED → COMPLETED, with direct QUEUED → RUNNING when setup is not required and guarded cancellation. A routing revision is an immutable ordered snapshot with unique operation sequence and code. Parallel branches, predecessor dependencies, alternate resources and explicit rework loops remain future extensions; the current list is a simple ordered baseline, not a claim to model every process topology. Initial immutable production-report and genealogy-record value models now exist; query/traversal, cross-record reconciliation and rework lineage remain future work. Initial material requirement, issue, consumption, return and variance facts also exist. Idempotency keys are carried as facts, but deduplication, cumulative return limits and issue/consumption reconciliation must be enforced by application/persistence workflows; these records do not own stock balances or reservations.
