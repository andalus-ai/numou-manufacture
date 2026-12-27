package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Opaque lot or serial identifier owned by Product/Supply Chain or an external source. */
public record LotReference(String value) {
    public LotReference {
        value = Objects.requireNonNull(value, "value").trim();
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }
    public static LotReference of(String value) { return new LotReference(value); }
}
