package tech.kayys.numou.manufacture.spi;

/**
 * Outbound port to Supply Chain. Implementations must honor idempotencyKey across retries;
 * Manufacture never persists or mutates the external stock reservation itself.
 */
public interface MaterialReservationPort {
    MaterialReservationResult requestReservation(MaterialReservationRequest request);
}
