package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class OperationExecutionTest {
    private static final Instant CREATED = Instant.parse("2026-01-01T08:00:00Z");

    private OperationExecution execution() {
        RoutingDefinitionRevision routing = new RoutingDefinitionRevision(
                new RoutingRevisionRef("routing:widget", "rev-4"), "Widget",
                CREATED, List.of(new OperationDefinition(10, "ASSEMBLE", "Assemble")));
        return OperationExecution.queued(OperationExecutionId.of("exec-1"), "tenant-a",
                ManufacturingOrderId.of("mo-1"), routing, "ASSEMBLE", CREATED);
    }

    @Test
    void supportsSetupRunPauseResumeAndCompletion() {
        OperationExecution execution = execution();
        execution.beginSetup(CREATED.plusSeconds(10));
        execution.beginRun(CREATED.plusSeconds(20));
        execution.pause(CREATED.plusSeconds(40));
        execution.resume(CREATED.plusSeconds(50));
        execution.complete(CREATED.plusSeconds(80));

        assertEquals(OperationExecution.Status.COMPLETED, execution.status());
        assertEquals(CREATED.plusSeconds(80), execution.completedAt());
        assertEquals(10, execution.operationSequence());
        assertEquals("rev-4", execution.routingRevision().revision());
    }

    @Test
    void permitsDirectRunWhenSetupIsNotRequired() {
        OperationExecution execution = execution();
        execution.beginRun(CREATED.plusSeconds(1));
        execution.complete(CREATED.plusSeconds(2));
        assertEquals(OperationExecution.Status.COMPLETED, execution.status());
    }

    @Test
    void rejectsUnknownOperationAndInvalidTransitions() {
        RoutingDefinitionRevision routing = new RoutingDefinitionRevision(
                new RoutingRevisionRef("routing:widget", "rev-4"), "Widget",
                CREATED, List.of(new OperationDefinition(10, "ASSEMBLE", "Assemble")));
        assertThrows(IllegalArgumentException.class, () -> OperationExecution.queued(
                OperationExecutionId.of("exec-2"), "tenant-a", ManufacturingOrderId.of("mo-1"),
                routing, "PAINT", CREATED));
        OperationExecution execution = execution();
        assertThrows(IllegalStateException.class, () -> execution.pause(CREATED.plusSeconds(1)));
    }

    @Test
    void cancellationIsTerminalAndTimesAreMonotonic() {
        OperationExecution execution = execution();
        execution.beginRun(CREATED.plusSeconds(10));
        assertThrows(IllegalArgumentException.class, () -> execution.complete(CREATED.plusSeconds(9)));
        execution.cancel(CREATED.plusSeconds(20));
        assertEquals(OperationExecution.Status.CANCELLED, execution.status());
        assertThrows(IllegalStateException.class, () -> execution.beginRun(CREATED.plusSeconds(30)));
    }
}
