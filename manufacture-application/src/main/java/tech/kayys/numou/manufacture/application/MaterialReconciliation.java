package tech.kayys.numou.manufacture.application;

import java.util.List;
import java.util.Objects;
import tech.kayys.numou.manufacture.domain.MaterialConsumption;
import tech.kayys.numou.manufacture.domain.MaterialIssue;
import tech.kayys.numou.manufacture.domain.MaterialReturn;
import tech.kayys.numou.manufacture.domain.Quantity;

/** Deterministic reconciliation for one issue. Cross-record persistence and concurrency remain adapter concerns. */
public final class MaterialReconciliation {
    private MaterialReconciliation() {}

    public record Result(Quantity issued, Quantity consumed, Quantity returned, Quantity unaccounted) {}

    public static Result reconcile(MaterialIssue issue, List<MaterialConsumption> consumptions,
                                   List<MaterialReturn> returns) {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(consumptions, "consumptions");
        Objects.requireNonNull(returns, "returns");
        Quantity consumed = Quantity.of("0", issue.issuedQuantity().unitCode());
        for (MaterialConsumption fact : consumptions) {
            requireSameIssue(issue, fact.tenantId(), fact.manufacturingOrderId().value(), fact.sourceIssueRef());
            if (!issue.requirementCode().equals(fact.requirementCode())
                    || !issue.componentProductRef().equals(fact.componentProductRef())) {
                throw new IllegalArgumentException("consumption does not match the issue material requirement");
            }
            consumed = consumed.plus(fact.consumedQuantity());
        }
        Quantity returned = Quantity.of("0", issue.issuedQuantity().unitCode());
        for (MaterialReturn fact : returns) {
            requireSameIssue(issue, fact.tenantId(), fact.manufacturingOrderId().value(), fact.sourceIssueRef());
            returned = returned.plus(fact.returnedQuantity());
        }
        Quantity accounted = consumed.plus(returned);
        if (accounted.amount().compareTo(issue.issuedQuantity().amount()) > 0) {
            throw new IllegalStateException("consumed plus returned quantity exceeds issued quantity");
        }
        return new Result(issue.issuedQuantity(), consumed, returned, issue.issuedQuantity().minus(accounted));
    }

    private static void requireSameIssue(MaterialIssue issue, String tenantId, String orderId, String issueRef) {
        if (!issue.tenantId().equals(tenantId)
                || !issue.manufacturingOrderId().value().equals(orderId)
                || !issue.issueId().equals(issueRef)) {
            throw new IllegalArgumentException("material fact does not belong to the supplied issue");
        }
    }
}
