package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class MaterialExecutionTest {
    private static final ManufacturingOrderId ORDER = ManufacturingOrderId.of("MO-1");
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void requirementAndIssueAreExplicitAndPositive() {
        var requirement = new MaterialRequirement("RM-1", "product:steel", Quantity.of("12.5", "KG"));
        assertEquals("KG", requirement.requiredQuantity().unitCode());
        assertThrows(IllegalArgumentException.class,
                () -> new MaterialRequirement("RM-1", "product:steel", Quantity.of("0", "KG")));
        var issue = new MaterialIssue("ISS-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("10", "KG"), "supply-movement:42", "issue:tenant-1:ISS-1", NOW, "operator-1");
        assertEquals("supply-movement:42", issue.supplyChainMovementRef());
        assertThrows(IllegalArgumentException.class,
                () -> new MaterialIssue("ISS-2", "tenant-1", ORDER, "RM-1", "product:steel",
                        Quantity.of("0", "KG"), "movement:43", "key-2", NOW, "operator-1"));
    }

    @Test
    void consumptionAndReturnReferenceExternalFacts() {
        var consumption = new MaterialConsumption("CON-1", "tenant-1", ORDER, "RM-1", "product:steel",
                Quantity.of("8.75", "KG"), "ISS-1", "consume:1", NOW, "operator-1");
        var returned = new MaterialReturn("RET-1", "tenant-1", ORDER, "ISS-1",
                Quantity.of("1.25", "KG"), "supply-movement:44", "return:1", NOW, "operator-1");
        assertEquals("ISS-1", consumption.sourceIssueRef());
        assertEquals("supply-movement:44", returned.supplyChainMovementRef());
        assertThrows(IllegalArgumentException.class,
                () -> new MaterialReturn("RET-2", "tenant-1", ORDER, "ISS-1",
                        Quantity.of("0", "KG"), "movement:45", "return:2", NOW, "operator-1"));
    }

    @Test
    void variancePreservesDirectionWithoutNegativeQuantity() {
        var over = MaterialVariance.calculate(Quantity.of("10", "KG"), Quantity.of("12.5", "KG"));
        assertTrue(over.overConsumed());
        assertEquals(Quantity.of("2.5", "KG"), over.magnitude());

        var under = MaterialVariance.calculate(Quantity.of("10", "KG"), Quantity.of("8", "KG"));
        assertTrue(under.underConsumed());
        assertEquals(Quantity.of("2", "KG"), under.magnitude());

        assertTrue(MaterialVariance.calculate(Quantity.of("10", "KG"), Quantity.of("10", "KG")).onPlan());
        assertThrows(IllegalArgumentException.class,
                () -> MaterialVariance.calculate(Quantity.of("1", "KG"), Quantity.of("1", "L")));
    }
}
