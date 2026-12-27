package tech.kayys.numou.manufacture.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Planned-versus-actual comparison; magnitude is non-negative and direction carries the sign. */
public record MaterialVariance(Quantity planned, Quantity actual, Quantity magnitude, Direction direction) {
    public enum Direction { OVER_CONSUMED, UNDER_CONSUMED, ON_PLAN }

    public MaterialVariance {
        Objects.requireNonNull(planned, "planned");
        Objects.requireNonNull(actual, "actual");
        Objects.requireNonNull(magnitude, "magnitude");
        Objects.requireNonNull(direction, "direction");
        if (!planned.unitCode().equals(actual.unitCode()) || !planned.unitCode().equals(magnitude.unitCode())) {
            throw new IllegalArgumentException("planned, actual and magnitude units must match");
        }
        BigDecimal difference = actual.amount().subtract(planned.amount());
        if (magnitude.amount().compareTo(difference.abs()) != 0) {
            throw new IllegalArgumentException("magnitude must equal absolute actual-minus-planned");
        }
        Direction expected = difference.signum() > 0 ? Direction.OVER_CONSUMED
                : difference.signum() < 0 ? Direction.UNDER_CONSUMED : Direction.ON_PLAN;
        if (direction != expected) throw new IllegalArgumentException("direction does not match quantities");
    }

    public static MaterialVariance calculate(Quantity planned, Quantity actual) {
        Objects.requireNonNull(planned, "planned");
        Objects.requireNonNull(actual, "actual");
        if (!planned.unitCode().equals(actual.unitCode())) {
            throw new IllegalArgumentException("unit mismatch: " + planned.unitCode() + " != " + actual.unitCode());
        }
        BigDecimal difference = actual.amount().subtract(planned.amount());
        Direction direction = difference.signum() > 0 ? Direction.OVER_CONSUMED
                : difference.signum() < 0 ? Direction.UNDER_CONSUMED : Direction.ON_PLAN;
        return new MaterialVariance(planned, actual,
                new Quantity(difference.abs(), planned.unitCode()), direction);
    }

    public boolean overConsumed() { return direction == Direction.OVER_CONSUMED; }
    public boolean underConsumed() { return direction == Direction.UNDER_CONSUMED; }
    public boolean onPlan() { return direction == Direction.ON_PLAN; }
}
