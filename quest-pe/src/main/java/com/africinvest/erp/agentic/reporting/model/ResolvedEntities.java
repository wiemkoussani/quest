package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

public record ResolvedEntities(
        List<String> funds,        // canonical names
        List<String> deals,        // canonical names
        List<String> companies,    // canonical names
        List<String> regions,      // canonical names
        List<String> sectors,      // pass-through, not validated
        String timeframe,          // pass-through, not validated
        List<UnresolvedEntity> unresolved
) implements Serializable {

    public boolean hasAny() {
        return (funds != null && !funds.isEmpty())
                || (deals != null && !deals.isEmpty())
                || (companies != null && !companies.isEmpty())
                || (regions != null && !regions.isEmpty())
                || (sectors != null && !sectors.isEmpty())
                || (timeframe != null && !timeframe.isBlank());
    }

    public record UnresolvedEntity(
            String type,
            String original,
            List<String> suggestions
    ) implements Serializable {}
}
