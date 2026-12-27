package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Immutable reference to an externally or locally governed routing revision. */
public record RoutingRevisionRef(String routingId, String revision) {
    public RoutingRevisionRef {
        routingId = requireText(routingId, "routingId");
        revision = requireText(revision, "revision");
    }

    private static String requireText(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }
}
