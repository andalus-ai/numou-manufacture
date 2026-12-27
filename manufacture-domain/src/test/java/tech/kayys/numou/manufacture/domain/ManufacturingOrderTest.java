package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ManufacturingOrderTest {
    private static final Instant CREATED = Instant.parse("2026-01-01T08:00:00Z");

    private ManufacturingOrder order() {
        return ManufacturingOrder.draft(
                ManufacturingOrderId.of("mo-100"),
                "tenant-a",
                "product:widget",
                Quantity.of("100.000", "EA"),
                new RoutingRevisionRef("routing:widget", "rev-3"),
                CREATED);
    }

    @Test
    void followsDraftReleasedInProgressCompletedLifecycle() {
        ManufacturingOrder order = order();
        order.release(CREATED.plusSeconds(60));
        order.start(CREATED.plusSeconds(120));
        order.complete(Quantity.of("98", "EA"), CREATED.plusSeconds(600));

        assertEquals(ManufacturingOrder.Status.COMPLETED, order.status());
        assertEquals(Quantity.of("98", "EA"), order.reportedGoodOutput());
        assertEquals("rev-3", order.routingRevision().revision());
    }

    @Test
    void cannotStartBeforeRelease() {
        assertThrows(IllegalStateException.class, () -> order().start(CREATED.plusSeconds(1)));
    }

    @Test
    void cannotCompleteWithDifferentUnit() {
        ManufacturingOrder order = order();
        order.release(CREATED.plusSeconds(1));
        order.start(CREATED.plusSeconds(2));
        assertThrows(IllegalArgumentException.class,
                () -> order.complete(Quantity.of("10", "KG"), CREATED.plusSeconds(3)));
    }

    @Test
    void quantityArithmeticIsExactAndUnitSafe() {
        assertEquals(Quantity.of("0.3", "KG"),
                Quantity.of("0.1", "KG").plus(Quantity.of("0.2", "KG")));
        assertThrows(IllegalArgumentException.class,
                () -> Quantity.of("1", "KG").plus(Quantity.of("1", "EA")));
    }

    @Test
    void cancellationIsTerminal() {
        ManufacturingOrder order = order();
        order.cancel(CREATED.plusSeconds(1));
        assertEquals(ManufacturingOrder.Status.CANCELLED, order.status());
        assertThrows(IllegalStateException.class, () -> order.release(CREATED.plusSeconds(2)));
    }
}
