package com.africinvest.erp.service.monitoring;

import java.util.*;

public final class SnapshotDiff {

    private SnapshotDiff() {}

    /**
     * Compares two FinancialContextBuilder outputs line by line.
     * Returns ADDED entries (present in current, absent in previous) and
     * CHANGED entries (present in both with a different value).
     * On first-ever run (previous == null) returns empty list — the initial
     * snapshot is never treated as a bulk ADD.
     */
    public static List<SnapshotChange> diff(String previous, String current) {
        if (previous == null || current == null) return List.of();

        Map<String, String[]> prev = parse(previous);
        Map<String, String[]> curr = parse(current);

        List<SnapshotChange> changes = new ArrayList<>();
        for (Map.Entry<String, String[]> entry : curr.entrySet()) {
            String key   = entry.getKey();
            String[] val = entry.getValue(); // [section, label, value]
            if (!prev.containsKey(key)) {
                changes.add(new SnapshotChange(SnapshotChange.Kind.ADDED, val[0], val[1], null, val[2]));
            } else {
                String prevVal = prev.get(key)[2];
                if (!prevVal.equals(val[2])) {
                    changes.add(new SnapshotChange(SnapshotChange.Kind.CHANGED, val[0], val[1], prevVal, val[2]));
                }
            }
        }
        return changes;
    }

    /**
     * Parses a snapshot string into { "SECTION::label" → [section, label, value] }.
     * Handles the FinancialContextBuilder output format:
     *   - Section headers: "RETURN METRICS", "LEVERAGE", etc.
     *   - Value lines: "  label:   value" (2-space indent)
     *   - Sub-entries: "    - name: value" (4-space indent)
     */
    private static Map<String, String[]> parse(String snapshot) {
        Map<String, String[]> result = new LinkedHashMap<>();
        String currentSection = "";
        int subIndex = 0;

        for (String raw : snapshot.split("\n")) {
            String line = raw.stripTrailing();
            if (line.isBlank() || line.startsWith("===")) continue;

            if (!line.startsWith(" ")) {
                currentSection = line.strip();
                subIndex = 0;
                continue;
            }

            String stripped = line.strip();
            if (stripped.isEmpty()) continue;

            if (stripped.startsWith("- ")) {
                // sub-entry: "- LoanName: $amount (rate)"
                String subLabel = "entry_" + subIndex++;
                String key = currentSection + "::" + stripped;
                result.put(key, new String[]{currentSection, subLabel, stripped});
            } else {
                int colon = stripped.indexOf(':');
                if (colon > 0) {
                    String label = stripped.substring(0, colon).strip();
                    String value = stripped.substring(colon + 1).strip();
                    String key   = currentSection + "::" + label;
                    result.put(key, new String[]{currentSection, label, value});
                }
            }
        }
        return result;
    }
}
