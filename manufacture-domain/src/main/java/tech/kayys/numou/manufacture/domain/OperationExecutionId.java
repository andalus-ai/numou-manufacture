package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Opaque identifier for one execution of one operation on a manufacturing order. */
public record OperationExecutionId(String value) {
    public OperationExecutionId {
        value = Objects.requireNonNull(value, "value").trim();
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }

    public static OperationExecutionId of(String value) {
        return new OperationExecutionId(value);
    }
}
