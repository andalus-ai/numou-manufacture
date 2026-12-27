package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Objects;

/** Immutable fact that material was issued; Supply Chain owns the referenced stock movement. */
public record MaterialIssue(
        String issueId,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        String requirementCode,
        String componentProductRef,
        Quantity issuedQuantity,
        String supplyChainMovementRef,
        String idempotencyKey,
        Instant issuedAt,
        String issuedBy) {
    public MaterialIssue {
        issueId = required(issueId, "issueId");
        tenantId = required(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        requirementCode = required(requirementCode, "requirementCode");
        componentProductRef = required(componentProductRef, "componentProductRef");
        Objects.requireNonNull(issuedQuantity, "issuedQuantity");
        if (issuedQuantity.amount().signum() <= 0) throw new IllegalArgumentException("issuedQuantity must be positive");
        supplyChainMovementRef = required(supplyChainMovementRef, "supplyChainMovementRef");
        idempotencyKey = required(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(issuedAt, "issuedAt");
        issuedBy = required(issuedBy, "issuedBy");
    }

    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
