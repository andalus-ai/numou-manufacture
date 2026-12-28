package tech.kayys.numou.manufacture.spi;

import java.util.Objects;
import tech.kayys.numou.manufacture.domain.ManufacturingOrderId;
import tech.kayys.numou.manufacture.domain.Quantity;

/** Versioned-boundary-ready request to Supply Chain; this is not a local reservation. */
public record MaterialReservationRequest(
        String requestId,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        String requirementCode,
        String componentProductRef,
        Quantity requestedQuantity,
        String idempotencyKey) {
    public MaterialReservationRequest {
        requestId = required(requestId, "requestId");
        tenantId = required(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        requirementCode = required(requirementCode, "requirementCode");
        componentProductRef = required(componentProductRef, "componentProductRef");
        Objects.requireNonNull(requestedQuantity, "requestedQuantity");
        if (requestedQuantity.amount().signum() <= 0) throw new IllegalArgumentException("requestedQuantity must be positive");
        idempotencyKey = required(idempotencyKey, "idempotencyKey");
    }
    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
