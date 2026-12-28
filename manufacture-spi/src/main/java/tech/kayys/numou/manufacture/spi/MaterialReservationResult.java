package tech.kayys.numou.manufacture.spi;

import java.util.Objects;

/** Acknowledgement from Supply Chain; status and reservation identity remain externally authoritative. */
public record MaterialReservationResult(String reservationRef, Status status, String externalRevision) {
    public enum Status { RESERVED, PARTIALLY_RESERVED, UNAVAILABLE, PENDING }
    public MaterialReservationResult {
        reservationRef = required(reservationRef, "reservationRef");
        Objects.requireNonNull(status, "status");
        externalRevision = required(externalRevision, "externalRevision");
    }
    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
