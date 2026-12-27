package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable many-to-many transformation lineage. Multiple records can represent
 * successive transformations; multiple inputs and outputs in one record support
 * batch merge and split without assuming equal input/output units.
 */
public record GenealogyRecord(
        GenealogyRecordId id,
        String tenantId,
        ManufacturingOrderId manufacturingOrderId,
        List<GenealogyEntry> inputs,
        List<GenealogyEntry> outputs,
        Instant occurredAt,
        String recordedBy,
        String processReference) {

    public GenealogyRecord {
        Objects.requireNonNull(id, "id");
        tenantId = requireText(tenantId, "tenantId");
        Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        inputs = immutableEntries(inputs, "inputs");
        outputs = immutableEntries(outputs, "outputs");
        if (inputs.isEmpty()) throw new IllegalArgumentException("genealogy requires at least one input");
        if (outputs.isEmpty()) throw new IllegalArgumentException("genealogy requires at least one output");
        Objects.requireNonNull(occurredAt, "occurredAt");
        recordedBy = requireText(recordedBy, "recordedBy");
        processReference = requireText(processReference, "processReference");
    }

    private static List<GenealogyEntry> immutableEntries(List<GenealogyEntry> entries, String field) {
        Objects.requireNonNull(entries, field);
        List<GenealogyEntry> copy = entries.stream()
                .map(entry -> Objects.requireNonNull(entry, field + " entry"))
                .toList();
        Set<LotReference> lots = new HashSet<>();
        for (GenealogyEntry entry : copy) {
            if (!lots.add(entry.lot())) {
                throw new IllegalArgumentException("duplicate lot reference in " + field + ": " + entry.lot().value());
            }
        }
        return List.copyOf(copy);
    }

    private static String requireText(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return normalized;
    }
}
