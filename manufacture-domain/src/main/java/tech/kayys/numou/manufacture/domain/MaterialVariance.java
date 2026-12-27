package tech.kayys.numou.manufacture.domain;

import java.util.Objects;

/** Difference between actual consumption and planned requirement; positive means over-consumption. */
public record MaterialVariance(Quantity planned, Quantity actual, Quantity variance) {
    public MaterialVariance {
        Objects.requireNonNull(planned, "planned");
        Objects.requireNonNull(actual, "actual");
        Objects.requireNonNull(variance, "variance");
        if (!planned.unitCode().equals(actual.unitCode()) || !planned.unitCode().equals(variance.unitCode())) {
            throw new IllegalArgumentException("planned, actual and variance units must match");
        }
        if (variance.amount().compareTo(actual.amount().subtract(planned.amount())) != 0) {
            throw new IllegalArgumentException("variance must equal actual minus planned");
        }
    }

    public static MaterialVariance calculate(Quantity planned, Quantity actual) {
        Objects.requireNonNull(planned, "planned");
        Objects.requireNonNull(actual, "actual");
        if (!planned.unitCode().equals(actual.unitCode())) {
            throw new IllegalArgumentException("unit mismatch: " + planned.unitCode() + " != " + actual.unitCode());
        }
        java.math.BigDecimal difference = actual.amount().subtract(planned.amount());
        Quantity magnitude = new Quantity(difference.abs(), planned.unitCode());
        Quantity signed = new Quantity(difference.abs(), planned.unitCode());
        // Quantity is deliberately non-negative; direction is represented separately.
        return new MaterialVariance(planned, actual, signed);
    }

    public boolean overConsumed() { return actual.amount().compareTo(planned.amount()) > 0; }
    public boolean underConsumed() { return actual.amount().compareTo(planned.amount()) < 0; }
    public boolean onPlan() { return actual.amount().compareTo(planned.amount()) == 0; }
}
