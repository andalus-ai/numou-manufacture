package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Objects;

/** Immutable return fact linked to the originating issue and external stock movement. */
public record MaterialReturn(
        String returnId,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        String sourceIssueRef,
        Quantity returnedQuantity,
        String supplyChainMovementRef,
        String idempotencyKey,
        Instant returnedAt,
        String returnedBy) {
    public MaterialReturn {
        returnId = required(returnId, "returnId");
        tenantId = required(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        sourceIssueRef = required(sourceIssueRef, "sourceIssueRef");
        Objects.requireNonNull(returnedQuantity, "returnedQuantity");
        if (returnedQuantity.amount().signum() <= 0) throw new IllegalArgumentException("returnedQuantity must be positive");
        supplyChainMovementRef = required(supplyChainMovementRef, "supplyChainMovementRef");
        idempotencyKey = required(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(returnedAt, "returnedAt");
        returnedBy = required(returnedBy, "returnedBy");
    }

    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
