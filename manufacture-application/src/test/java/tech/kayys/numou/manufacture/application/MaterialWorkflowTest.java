package tech.kayys.numou.manufacture.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.manufacture.domain.*;
import tech.kayys.numou.manufacture.spi.*;

class MaterialWorkflowTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final ManufacturingOrderId ORDER = ManufacturingOrderId.of("MO-1");

    @Test
    void reservationDelegatesAnExplicitIdempotentRequest() {
        var requirement = new MaterialRequirement("RM-1", "product:steel", Quantity.of("10", "KG"));
        var service = new MaterialReservationService(request -> {
            assertEquals("tenant-1", request.tenantId());
            assertEquals("MO-1", request.manufacturingOrderId().value());
            assertEquals("reserve:MO-1:RM-1", request.idempotencyKey());
            assertEquals(Quantity.of("10", "KG"), request.requestedQuantity());
            return new MaterialReservationResult("sc-reservation:1",
                    MaterialReservationResult.Status.RESERVED, "revision:3");
        });
        var result = service.request("REQ-1", "tenant-1", ORDER, requirement, "reserve:MO-1:RM-1");
        assertEquals(MaterialReservationResult.Status.RESERVED, result.status());
    }

    @Test
    void reconciliationAccountsForConsumptionAndReturns() {
        var issue = new MaterialIssue("ISS-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("10", "KG"), "sc-movement:1", "issue:1", NOW, "operator");
        var consumed = new MaterialConsumption("CON-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("7.5", "KG"), "ISS-1", "consume:1", NOW, "operator");
        var returned = new MaterialReturn("RET-1", "tenant-1", ORDER, "ISS-1",
                Quantity.of("1.5", "KG"), "sc-movement:2", "return:1", NOW, "operator");
        var result = MaterialReconciliation.reconcile(issue, List.of(consumed), List.of(returned));
        assertEquals(Quantity.of("10", "KG"), result.issued());
        assertEquals(Quantity.of("7.5", "KG"), result.consumed());
        assertEquals(Quantity.of("1.5", "KG"), result.returned());
        assertEquals(Quantity.of("1", "KG"), result.unaccounted());
    }

    @Test
    void reconciliationRejectsOverAccountingAndForeignFacts() {
        var issue = new MaterialIssue("ISS-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("10", "KG"), "sc-movement:1", "issue:1", NOW, "operator");
        var excessive = new MaterialConsumption("CON-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("11", "KG"), "ISS-1", "consume:1", NOW, "operator");
        assertThrows(IllegalStateException.class,
                () -> MaterialReconciliation.reconcile(issue, List.of(excessive), List.of()));
        var foreign = new MaterialConsumption("CON-2", "tenant-2", ORDER, "RM-1", "product:steel",
                Quantity.of("1", "KG"), "ISS-1", "consume:2", NOW, "operator");
        assertThrows(IllegalArgumentException.class,
                () -> MaterialReconciliation.reconcile(issue, List.of(foreign), List.of()));
    }
}
