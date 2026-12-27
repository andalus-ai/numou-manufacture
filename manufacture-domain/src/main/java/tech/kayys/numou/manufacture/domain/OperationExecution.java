package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Lifecycle aggregate for a single routing operation execution.
 * It records operational state only; labor, machine and output measurements are separate facts.
 */
public final class OperationExecution {
    public enum Status { QUEUED, SETUP, RUNNING, PAUSED, COMPLETED, CANCELLED }

    private final OperationExecutionId id;
    private final String tenantId;
    private final ManufacturingOrderId manufacturingOrderId;
    private final RoutingRevisionRef routingRevision;
    private final int operationSequence;
    private final String operationCode;
    private final Instant createdAt;
    private Status status = Status.QUEUED;
    private Instant setupStartedAt;
    private Instant runStartedAt;
    private Instant pausedAt;
    private Instant completedAt;
    private Instant cancelledAt;

    private OperationExecution(OperationExecutionId id, String tenantId,
            ManufacturingOrderId manufacturingOrderId, RoutingRevisionRef routingRevision,
            OperationDefinition operation, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.tenantId = requireText(tenantId, "tenantId");
        this.manufacturingOrderId = Objects.requireNonNull(manufacturingOrderId, "manufacturingOrderId");
        this.routingRevision = Objects.requireNonNull(routingRevision, "routingRevision");
        Objects.requireNonNull(operation, "operation");
        this.operationSequence = operation.sequence();
        this.operationCode = operation.operationCode();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public static OperationExecution queued(OperationExecutionId id, String tenantId,
            ManufacturingOrderId manufacturingOrderId, RoutingDefinitionRevision routing,
            String operationCode, Instant createdAt) {
        Objects.requireNonNull(routing, "routing");
        String code = requireText(operationCode, "operationCode");
        OperationDefinition operation = routing.operations().stream()
                .filter(candidate -> candidate.operationCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("operation not found in routing revision: " + code));
        return new OperationExecution(id, tenantId, manufacturingOrderId, routing.reference(), operation, createdAt);
    }

    public void beginSetup(Instant at) {
        requireStatus(Status.QUEUED);
        setupStartedAt = requireAtOrAfter(at, createdAt, "setup");
        status = Status.SETUP;
    }

    public void beginRun(Instant at) {
        if (status != Status.SETUP && status != Status.QUEUED) {
            throw new IllegalStateException("operation must be queued or in setup to begin running");
        }
        Instant lowerBound = status == Status.SETUP ? setupStartedAt : createdAt;
        runStartedAt = requireAtOrAfter(at, lowerBound, "run");
        status = Status.RUNNING;
    }

    public void pause(Instant at) {
        requireStatus(Status.RUNNING);
        pausedAt = requireAtOrAfter(at, runStartedAt, "pause");
        status = Status.PAUSED;
    }

    public void resume(Instant at) {
        requireStatus(Status.PAUSED);
        runStartedAt = requireAtOrAfter(at, pausedAt, "resume");
        status = Status.RUNNING;
    }

    public void complete(Instant at) {
        requireStatus(Status.RUNNING);
        completedAt = requireAtOrAfter(at, runStartedAt, "completion");
        status = Status.COMPLETED;
    }

    public void cancel(Instant at) {
        if (status == Status.COMPLETED || status == Status.CANCELLED) {
            throw new IllegalStateException("terminal operation execution cannot be cancelled");
        }
        Instant lowerBound = switch (status) {
            case QUEUED -> createdAt;
            case SETUP -> setupStartedAt;
            case RUNNING -> runStartedAt;
            case PAUSED -> pausedAt;
            default -> throw new IllegalStateException("unsupported operation state: " + status);
        };
        cancelledAt = requireAtOrAfter(at, lowerBound, "cancellation");
        status = Status.CANCELLED;
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw new IllegalStateException("expected status " + expected + " but was " + status);
        }
    }

    private static Instant requireAtOrAfter(Instant at, Instant lowerBound, String action) {
        Objects.requireNonNull(at, action + "At");
        if (at.isBefore(lowerBound)) throw new IllegalArgumentException(action + " time cannot precede prior lifecycle time");
        return at;
    }

    private static String requireText(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return normalized;
    }

    public OperationExecutionId id() { return id; }
    public String tenantId() { return tenantId; }
    public ManufacturingOrderId manufacturingOrderId() { return manufacturingOrderId; }
    public RoutingRevisionRef routingRevision() { return routingRevision; }
    public int operationSequence() { return operationSequence; }
    public String operationCode() { return operationCode; }
    public Instant createdAt() { return createdAt; }
    public Status status() { return status; }
    public Instant setupStartedAt() { return setupStartedAt; }
    public Instant runStartedAt() { return runStartedAt; }
    public Instant pausedAt() { return pausedAt; }
    public Instant completedAt() { return completedAt; }
    public Instant cancelledAt() { return cancelledAt; }
}
