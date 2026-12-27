package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Opaque capability-owned identifier; it is not a Product or Supply Chain identifier. */
public record ManufacturingOrderId(String value) {
    public ManufacturingOrderId {
        value = Objects.requireNonNull(value, "value").trim();
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }

    public static ManufacturingOrderId of(String value) {
        return new ManufacturingOrderId(value);
    }
}
