package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoutingDefinitionRevisionTest {
    private final RoutingRevisionRef ref = new RoutingRevisionRef("routing:assembly", "r2");

    @Test
    void sortsAndFreezesOperationsBySequence() {
        RoutingDefinitionRevision routing = new RoutingDefinitionRevision(ref, "Assembly",
                Instant.parse("2026-01-01T00:00:00Z"),
                List.of(new OperationDefinition(20, "PACK", "Pack"),
                        new OperationDefinition(10, "ASSEMBLE", "Assemble")));

        assertEquals(List.of(10, 20),
                routing.operations().stream().map(OperationDefinition::sequence).toList());
        assertThrows(UnsupportedOperationException.class,
                () -> routing.operations().add(new OperationDefinition(30, "SHIP", "Ship")));
    }

    @Test
    void rejectsDuplicateSequenceAndOperationCode() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingDefinitionRevision(ref, "Assembly",
                Instant.EPOCH, List.of(new OperationDefinition(10, "A", "A"),
                        new OperationDefinition(10, "B", "B"))));
        assertThrows(IllegalArgumentException.class, () -> new RoutingDefinitionRevision(ref, "Assembly",
                Instant.EPOCH, List.of(new OperationDefinition(10, "A", "A"),
                        new OperationDefinition(20, "A", "A2"))));
    }
}
