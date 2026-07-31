package com.africinvest.erp.service.monitoring;

public record SnapshotChange(Kind kind, String section, String label, String oldValue, String newValue) {

    public enum Kind { ADDED, CHANGED }

    public String formatted() {
        return switch (kind) {
            case ADDED   -> "ADDED   " + section + "  " + label + ": " + newValue;
            case CHANGED -> "CHANGED " + section + "  " + label + ": " + oldValue + " → " + newValue;
        };
    }
}
