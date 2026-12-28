package tech.kayys.numou.manufacture.application;

import java.util.Objects;
import tech.kayys.numou.manufacture.domain.MaterialRequirement;
import tech.kayys.numou.manufacture.domain.ManufacturingOrderId;
import tech.kayys.numou.manufacture.spi.MaterialReservationPort;
import tech.kayys.numou.manufacture.spi.MaterialReservationRequest;
import tech.kayys.numou.manufacture.spi.MaterialReservationResult;

/** Application orchestration for requesting a Supply Chain reservation. */
public final class MaterialReservationService {
    private final MaterialReservationPort reservationPort;

    public MaterialReservationService(MaterialReservationPort reservationPort) {
        this.reservationPort = Objects.requireNonNull(reservationPort, "reservationPort");
    }

    public MaterialReservationResult request(
            String requestId,
            String tenantId,
            ManufacturingOrderId orderId,
            MaterialRequirement requirement,
            String idempotencyKey) {
        Objects.requireNonNull(requirement, "requirement");
        var request = new MaterialReservationRequest(requestId, tenantId, orderId,
                requirement.requirementCode(), requirement.componentProductRef(),
                requirement.requiredQuantity(), idempotencyKey);
        return Objects.requireNonNull(reservationPort.requestReservation(request),
                "Supply Chain reservation response");
    }
}
