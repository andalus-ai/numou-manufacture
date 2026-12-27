# ADR-001: Manufacturing Capability Ownership

- **Status:** Proposed baseline
- **Date:** 2026-12-28
- **Decision owners:** Numou architecture governance

## Context
Manufacturing requires coherent invariants spanning production definitions, order execution, resource operations, material consumption, output reporting, genealogy and quality disposition. The previous Core ownership matrix grouped manufacturing with Supply Chain. That grouping conflates stock/procurement invariants with transformation/production invariants and creates pressure to make one capability own both inventory and factory execution.

## Decision
Establish numou-manufacture as the canonical owner of manufacturing transformation and execution. Supply Chain remains authoritative for inventory, warehouse, procurement, purchasing, supplier operations, reservations and stock ledger. Manufacture requests/records material issue and return through Supply Chain contracts; it never writes stock balances.

Manufacture owns production order lifecycle, revision-pinned routing/operations, work-center execution facts, production reporting, input/output genealogy and manufacturing-specific quality disposition.

## Consequences
- Manufacturing is independently composable and may run in-process or as a service.
- Existing manufacturing/BOM/work-order/quality source must be inventoried and migrated only after source/test parity and consumer analysis.
- Supply Chain must retain only its own stock/procurement/fulfillment invariants; no code is deleted by this ADR.
- Product, Project, Workforce, Asset, Document, Finance, Logistics and Core are integrated by public contracts.
- Industry-specific policies remain versioned extensions.
- Catalog and Core ownership matrix must be updated together with this decision.
