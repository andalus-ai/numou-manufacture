package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Objects;

/** Immutable actual-consumption fact; it never mutates inventory or creates a stock movement. */
public record MaterialConsumption(
        String consumptionId,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        String requirementCode,
        String componentProductRef,
        Quantity consumedQuantity,
        String sourceIssueRef,
        String idempotencyKey,
        Instant consumedAt,
        String recordedBy) {
    public MaterialConsumption {
        consumptionId = required(consumptionId, "consumptionId");
        tenantId = required(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        requirementCode = required(requirementCode, "requirementCode");
        componentProductRef = required(componentProductRef, "componentProductRef");
        Objects.requireNonNull(consumedQuantity, "consumedQuantity");
        if (consumedQuantity.amount().signum() <= 0) throw new IllegalArgumentException("consumedQuantity must be positive");
        sourceIssueRef = required(sourceIssueRef, "sourceIssueRef");
        idempotencyKey = required(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(consumedAt, "consumedAt");
        recordedBy = required(recordedBy, "recordedBy");
    }

    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
