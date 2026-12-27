package tech.kayys.numou.manufacture.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable production quantity/time facts for one order and optional operation.
 * Corrections are represented by a new report referencing the superseded report;
 * accepted facts are never mutated in place.
 */
public record ProductionReport(
        ProductionReportId id,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        OperationExecutionId operationExecutionId,
        Quantity goodOutput,
        Quantity scrapOutput,
        Quantity reworkOutput,
        Duration laborTime,
        Duration machineTime,
        Instant reportedAt,
        String reportedBy,
        ProductionReportId supersedes) {

    public ProductionReport {
        Objects.requireNonNull(id, "id");
        tenantId = requireText(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        Objects.requireNonNull(goodOutput, "goodOutput");
        Objects.requireNonNull(scrapOutput, "scrapOutput");
        Objects.requireNonNull(reworkOutput, "reworkOutput");
        if (!goodOutput.unitCode().equals(scrapOutput.unitCode())
                || !goodOutput.unitCode().equals(reworkOutput.unitCode())) {
            throw new IllegalArgumentException("good, scrap and rework output must use the same unit");
        }
        laborTime = requireNonNegative(laborTime, "laborTime");
        machineTime = requireNonNegative(machineTime, "machineTime");
        Objects.requireNonNull(reportedAt, "reportedAt");
        reportedBy = requireText(reportedBy, "reportedBy");
        if (supersedes != null && supersedes.equals(id)) {
            throw new IllegalArgumentException("report cannot supersede itself");
        }
        if (goodOutput.amount().signum() == 0 && scrapOutput.amount().signum() == 0
                && reworkOutput.amount().signum() == 0) {
            throw new IllegalArgumentException("at least one output quantity must be positive");
        }
    }

    public Quantity totalReportedOutput() {
        return goodOutput.plus(scrapOutput).plus(reworkOutput);
    }

    private static Duration requireNonNegative(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isNegative()) throw new IllegalArgumentException(field + " must not be negative");
        return value;
    }

    private static String requireText(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return normalized;
    }
}
