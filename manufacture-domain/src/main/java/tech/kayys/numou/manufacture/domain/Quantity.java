package tech.kayys.numou.manufacture.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Exact measured quantity paired with its unit. No implicit cross-unit conversion is performed. */
public record Quantity(BigDecimal amount, String unitCode) {
    public Quantity {
        Objects.requireNonNull(amount, "amount");
        unitCode = Objects.requireNonNull(unitCode, "unitCode").trim().toUpperCase();
        if (amount.signum() < 0) throw new IllegalArgumentException("amount must not be negative");
        if (unitCode.isBlank()) throw new IllegalArgumentException("unitCode must not be blank");
        amount = amount.stripTrailingZeros();
    }

    public static Quantity of(String amount, String unitCode) {
        return new Quantity(new BigDecimal(amount), unitCode);
    }

    public Quantity plus(Quantity other) {
        requireSameUnit(other);
        return new Quantity(amount.add(other.amount), unitCode);
    }

    public Quantity minus(Quantity other) {
        requireSameUnit(other);
        BigDecimal result = amount.subtract(other.amount);
        if (result.signum() < 0) throw new IllegalArgumentException("quantity cannot become negative");
        return new Quantity(result, unitCode);
    }

    public Quantity multiply(BigDecimal factor) {
        Objects.requireNonNull(factor, "factor");
        if (factor.signum() < 0) throw new IllegalArgumentException("factor must not be negative");
        return new Quantity(amount.multiply(factor), unitCode);
    }

    public Quantity rescale(int scale, RoundingMode roundingMode) {
        if (scale < 0) throw new IllegalArgumentException("scale must not be negative");
        return new Quantity(amount.setScale(scale, Objects.requireNonNull(roundingMode)), unitCode);
    }

    private void requireSameUnit(Quantity other) {
        Objects.requireNonNull(other, "other");
        if (!unitCode.equals(other.unitCode)) {
            throw new IllegalArgumentException("unit mismatch: " + unitCode + " != " + other.unitCode);
        }
    }
}
