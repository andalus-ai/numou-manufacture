package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Quantity of a referenced lot/serial participating in one transformation. */
public record GenealogyEntry(LotReference lot, Quantity quantity) {
    public GenealogyEntry {
        Objects.requireNonNull(lot, "lot");
        Objects.requireNonNull(quantity, "quantity");
        if (quantity.amount().signum() <= 0) {
            throw new IllegalArgumentException("genealogy quantity must be greater than zero");
        }
    }
}
