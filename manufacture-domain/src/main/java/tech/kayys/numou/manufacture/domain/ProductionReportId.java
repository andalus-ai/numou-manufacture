package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Opaque identifier for an immutable production report fact. */
public record ProductionReportId(String value) {
    public ProductionReportId {
        value = Objects.requireNonNull(value, "value").trim();
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }
    public static ProductionReportId of(String value) { return new ProductionReportId(value); }
}
