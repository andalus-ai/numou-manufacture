package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable, ordered snapshot of a routing. A new revision is created for every
 * process change; existing manufacturing orders keep their pinned revision.
 */
public record RoutingDefinitionRevision(
        RoutingRevisionRef reference,
        String name,
        Instant effectiveFrom,
        List<OperationDefinition> operations) {

    public RoutingDefinitionRevision {
        Objects.requireNonNull(reference, "reference");
        name = requireText(name, "name");
        Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        Objects.requireNonNull(operations, "operations");
        if (operations.isEmpty()) throw new IllegalArgumentException("routing must contain at least one operation");

        List<OperationDefinition> ordered = operations.stream()
                .map(operation -> Objects.requireNonNull(operation, "operation"))
                .sorted(Comparator.comparingInt(OperationDefinition::sequence))
                .toList();
        Set<Integer> sequences = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (OperationDefinition operation : ordered) {
            if (!sequences.add(operation.sequence())) {
                throw new IllegalArgumentException("duplicate operation sequence: " + operation.sequence());
            }
            if (!codes.add(operation.operationCode())) {
                throw new IllegalArgumentException("duplicate operation code: " + operation.operationCode());
            }
        }
        operations = List.copyOf(ordered);
    }

    private static String requireText(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return normalized;
    }
}
