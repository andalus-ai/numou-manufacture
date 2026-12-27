package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Immutable operation step in a specific routing revision. */
public record OperationDefinition(int sequence, String operationCode, String name) {
    public OperationDefinition {
        if (sequence < 1) throw new IllegalArgumentException("sequence must be positive");
        operationCode = requireText(operationCode, "operationCode");
        name = requireText(name, "name");
    }

    private static String requireText(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return normalized;
    }
}
