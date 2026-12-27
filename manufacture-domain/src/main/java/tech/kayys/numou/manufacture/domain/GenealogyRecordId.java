package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Opaque identifier for an immutable material-to-output transformation record. */
public record GenealogyRecordId(String value) {
    public GenealogyRecordId {
        value = Objects.requireNonNull(value, "value").trim();
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }
    public static GenealogyRecordId of(String value) { return new GenealogyRecordId(value); }
}
