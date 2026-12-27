package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Planned input requirement for one manufacturing order; it does not reserve stock. */
public record MaterialRequirement(
        String requirementCode,
        String componentProductRef,
        Quantity requiredQuantity) {
    public MaterialRequirement {
        requirementCode = required(requirementCode, "requirementCode");
        componentProductRef = required(componentProductRef, "componentProductRef");
        Objects.requireNonNull(requiredQuantity, "requiredQuantity");
        if (requiredQuantity.amount().signum() <= 0) {
            throw new IllegalArgumentException("requiredQuantity must be positive");
        }
    }

    private static String required(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
