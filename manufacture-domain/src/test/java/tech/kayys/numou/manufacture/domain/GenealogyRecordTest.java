package tech.kayys.numou.manufacture.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class GenealogyRecordTest {
    @Test
    void supportsManyInputsToManyOutputsForMergeAndSplit() {
        GenealogyRecord record = new GenealogyRecord(GenealogyRecordId.of("gen-1"), "tenant-a",
                ManufacturingOrderId.of("mo-1"),
                List.of(new GenealogyEntry(LotReference.of("raw-1"), Quantity.of("2", "KG")),
                        new GenealogyEntry(LotReference.of("raw-2"), Quantity.of("3", "KG"))),
                List.of(new GenealogyEntry(LotReference.of("finished-1"), Quantity.of("2", "EA")),
                        new GenealogyEntry(LotReference.of("finished-2"), Quantity.of("1", "EA"))),
                Instant.EPOCH, "operator:1", "operation:mix");
        assertEquals(2, record.inputs().size());
        assertEquals(2, record.outputs().size());
        assertThrows(UnsupportedOperationException.class,
                () -> record.inputs().add(new GenealogyEntry(LotReference.of("raw-3"), Quantity.of("1", "KG"))));
    }

    @Test
    void requiresBothSidesAndRejectsDuplicateLotsWithinOneSide() {
        assertThrows(IllegalArgumentException.class, () -> new GenealogyRecord(
                GenealogyRecordId.of("gen-2"), "tenant-a", ManufacturingOrderId.of("mo-1"),
                List.of(), List.of(new GenealogyEntry(LotReference.of("out"), Quantity.of("1", "EA"))),
                Instant.EPOCH, "operator:1", "operation:pack"));
        assertThrows(IllegalArgumentException.class, () -> new GenealogyRecord(
                GenealogyRecordId.of("gen-2"), "tenant-a", ManufacturingOrderId.of("mo-1"),
                List.of(new GenealogyEntry(LotReference.of("raw"), Quantity.of("1", "KG")),
                        new GenealogyEntry(LotReference.of("raw"), Quantity.of("2", "KG"))),
                List.of(new GenealogyEntry(LotReference.of("out"), Quantity.of("1", "EA"))),
                Instant.EPOCH, "operator:1", "operation:pack"));
    }

    @Test
    void rejectsZeroOrNegativeGenealogyQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> new GenealogyEntry(LotReference.of("raw"), Quantity.of("0", "KG")));
    }
}
