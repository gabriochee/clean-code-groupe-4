package fr.revue.infrastructure.web.evaluation;

import java.math.BigDecimal;

public record ReviewRequest(BigDecimal measuredValue, Boolean forceConformity) {

    public boolean isConformityForced() {
        return Boolean.TRUE.equals(forceConformity);
    }
}
