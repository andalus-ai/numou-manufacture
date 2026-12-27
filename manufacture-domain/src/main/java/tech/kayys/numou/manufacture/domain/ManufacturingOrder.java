package tech.kayys.numou.manufacture.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate root for a single production order. It snapshots the product reference,
 * requested quantity and routing revision at creation; it does not own inventory or finance.
 */
public final class ManufacturingOrder {
    public enum Status { DRAFT, RELEASED, IN_PROGRESS, COMPLETED, CANCELLED }

    private final ManufacturingOrderId id;
    private final String tenantId;
    private final String productRef;
    private final Quantity plannedQuantity;
    private final RoutingRevisionRef routingRevision;
    private final Instant createdAt;
    private Status status;
    private Instant releasedAt;
    private Instant startedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private Quantity reportedGoodOutput;

    private ManufacturingOrder(ManufacturingOrderId id, String tenantId, String productRef,
            Quantity plannedQuantity, RoutingRevisionRef routingRevision, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.tenantId = requireText(tenantId, "tenantId");
        this.productRef = requireText(productRef, "productRef");
        this.plannedQuantity = Objects.requireNonNull(plannedQuantity, "plannedQuantity");
        if (plannedQuantity.amount().signum() <= 0) {
            throw new IllegalArgumentException("plannedQuantity must be greater than zero");
        }
        this.routingRevision = Objects.requireNonNull(routingRevision, "routingRevision");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.status = Status.DRAFT;
    }

    public static ManufacturingOrder draft(ManufacturingOrderId id, String tenantId, String productRef,
            Quantity plannedQuantity, RoutingRevisionRef routingRevision, Instant createdAt) {
        return new ManufacturingOrder(id, tenantId, productRef, plannedQuantity, routingRevision, createdAt);
    }

    public void release(Instant at) {
        requireStatus(Status.DRAFT);
        releasedAt = requireAfter(at, createdAt, "release");
        status = Status.RELEASED;
    }

    public void start(Instant at) {
        requireStatus(Status.RELEASED);
        startedAt = requireAfter(at, releasedAt, "start");
        status = Status.IN_PROGRESS;
    }

    public void complete(Quantity goodOutput, Instant at) {
        requireStatus(Status.IN_PROGRESS);
        Objects.requireNonNull(goodOutput, "goodOutput");
        if (!plannedQuantity.unitCode().equals(goodOutput.unitCode())) {
            throw new IllegalArgumentException("reported output unit must match planned quantity unit");
        }
        if (goodOutput.amount().signum() <= 0) {
            throw new IllegalArgumentException("reported good output must be greater than zero");
        }
        completedAt = requireAfter(at, startedAt, "completion");
        reportedGoodOutput = goodOutput;
        status = Status.COMPLETED;
    }

    public void cancel(Instant at) {
        if (status == Status.COMPLETED || status == Status.CANCELLED) {
            throw new IllegalStateException("terminal order cannot be cancelled");
        }
        Instant lowerBound = switch (status) {
            case DRAFT -> createdAt;
            case RELEASED -> releasedAt;
            case IN_PROGRESS -> startedAt;
            default -> throw new IllegalStateException("unsupported order state: " + status);
        };
        cancelledAt = requireAfter(at, lowerBound, "cancellation");
        status = Status.CANCELLED;
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw new IllegalStateException("expected status " + expected + " but was " + status);
        }
    }

    private static Instant requireAfter(Instant at, Instant lowerBound, String action) {
        Objects.requireNonNull(at, action + "At");
        if (at.isBefore(lowerBound)) throw new IllegalArgumentException(action + " time cannot precede prior lifecycle time");
        return at;
    }

    private static String requireText(String value, String name) {
        String normalized = Objects.requireNonNull(value, name).trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return normalized;
    }

    public ManufacturingOrderId id() { return id; }
    public String tenantId() { return tenantId; }
    public String productRef() { return productRef; }
    public Quantity plannedQuantity() { return plannedQuantity; }
    public RoutingRevisionRef routingRevision() { return routingRevision; }
    public Instant createdAt() { return createdAt; }
    public Status status() { return status; }
    public Instant releasedAt() { return releasedAt; }
    public Instant startedAt() { return startedAt; }
    public Instant completedAt() { return completedAt; }
    public Instant cancelledAt() { return cancelledAt; }
    public Quantity reportedGoodOutput() { return reportedGoodOutput; }
}
