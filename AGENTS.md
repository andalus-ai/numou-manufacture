# Numou Manufacture Contributor and Agent Guidelines

## Before changing code
1. Read README.md, the capability contract, domain model and integration boundaries.
2. Inspect existing contracts before introducing a second owner for Product, Inventory, Project, Workforce, Asset, Document or Finance concepts.
3. Make one coherent milestone-sized change with acceptance criteria; do not scatter speculative modules.
4. Preserve public API, event, persistence and lifecycle compatibility. Document intentional changes.

## Architecture rules
- manufacture-domain is pure Java. No Quarkus, Jakarta, Hibernate, Jackson, Mutiny, messaging, persistence or vendor dependencies.
- manufacture-application orchestrates use cases through ports; it must not depend on adapters.
- manufacture-spi contains narrow public contracts. Do not expose persistence entities or internal implementation.
- manufacture-adapter contains infrastructure integrations. Framework-specific runtime composition belongs here or in a later runtime module.
- Refer to external capabilities by stable IDs and explicit contract versions. Never share tables or import sibling persistence models.
- Model UoM and quantity precision explicitly. Never use binary floating point for measured or financial quantities.
- Preserve tenant, actor, correlation, causation, idempotency and revision context at application/integration boundaries.
- Use durable outbox/inbox patterns where delivery and replay guarantees require them; do not publish integration events before commit.
- Quality, safety, regulatory and jurisdictional policies are configurable/versioned profiles, not universal hard-coded assumptions.
- Do not add a Quarkus extension or runtime dependency to the domain. Align framework integration with the Numou shared parent and supported Quarkus 4.x baseline after verifying managed versions.

## Testing
- Test aggregate invariants, legal/illegal transitions, revision pinning, quantity precision and genealogy consistency.
- Add architecture tests for forbidden dependencies and module boundaries.
- Add adapter contract, tenant-isolation, idempotency and concurrency tests when persistence/adapters exist.
- Run the narrowest module tests, then the root reactor. Report exact commands, outcomes and environmental skips.
- Never claim compilation, CI, release or production readiness without tool evidence.

## Scope discipline
- Product owns product/variant/specification/SKU identity.
- Supply Chain owns inventory ledger, reservations, warehouse, procurement and supplier operations.
- Manufacture owns production orders, routings, operations, work-center execution, material consumption/output facts, genealogy and manufacturing quality disposition.
- Project owns generic project lifecycle; Workforce owns worker/employment lifecycle; Asset owns generic asset lifecycle; Finance owns ledger/cost accounting.
- Do not silently transfer or delete source code from another repository. Source extraction requires inventory, parity, independent builds, publication and consumer migration evidence.

## Change management
For domain-semantic changes, add/update an ADR under docs/adr/. Update the capability contract and README when public ownership changes. Do not merge PRs or make destructive changes without explicit authorization.
