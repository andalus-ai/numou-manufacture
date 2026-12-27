package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ProductionReportTest {
    private ProductionReport report() {
        return new ProductionReport(ProductionReportId.of("pr-1"), "tenant-a",
                ManufacturingOrderId.of("mo-1"), OperationExecutionId.of("op-1"),
                Quantity.of("90", "EA"), Quantity.of("5", "EA"), Quantity.of("3", "EA"),
                Duration.ofMinutes(30), Duration.ofMinutes(25),
                Instant.parse("2026-01-01T09:00:00Z"), "worker:1", null);
    }

    @Test
    void recordsDistinctOutputCategoriesAndTimeFacts() {
        ProductionReport report = report();
        assertEquals(Quantity.of("98", "EA"), report.totalReportedOutput());
        assertEquals(Duration.ofMinutes(30), report.laborTime());
    }

    @Test
    void rejectsMixedUnitsNegativeTimeAndEmptyOutput() {
        assertThrows(IllegalArgumentException.class, () -> new ProductionReport(
                ProductionReportId.of("pr-2"), "tenant-a", ManufacturingOrderId.of("mo-1"), null,
                Quantity.of("1", "EA"), Quantity.of("1", "KG"), Quantity.of("0", "EA"),
                Duration.ZERO, Duration.ZERO, Instant.EPOCH, "worker:1", null));
        assertThrows(IllegalArgumentException.class, () -> new ProductionReport(
                ProductionReportId.of("pr-2"), "tenant-a", ManufacturingOrderId.of("mo-1"), null,
                Quantity.of("0", "EA"), Quantity.of("0", "EA"), Quantity.of("0", "EA"),
                Duration.ZERO, Duration.ZERO, Instant.EPOCH, "worker:1", null));
        assertThrows(IllegalArgumentException.class, () -> new ProductionReport(
                ProductionReportId.of("pr-2"), "tenant-a", ManufacturingOrderId.of("mo-1"), null,
                Quantity.of("1", "EA"), Quantity.of("0", "EA"), Quantity.of("0", "EA"),
                Duration.ofSeconds(-1), Duration.ZERO, Instant.EPOCH, "worker:1", null));
    }

    @Test
    void correctionsReferenceSupersededReportWithoutMutatingIt() {
        ProductionReport original = report();
        ProductionReport correction = new ProductionReport(ProductionReportId.of("pr-2"), "tenant-a",
                original.manufacturingOrderId(), original.operationExecutionId(),
                Quantity.of("91", "EA"), Quantity.of("4", "EA"), Quantity.of("3", "EA"),
                original.laborTime(), original.machineTime(), Instant.parse("2026-01-01T09:05:00Z"),
                "supervisor:1", original.id());
        assertEquals(original.id(), correction.supersedes());
        assertEquals(Quantity.of("90", "EA"), original.goodOutput());
    }
}
