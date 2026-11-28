package com.portfolio;

public enum RiskProfile {

    CONSERVATIVE,
    BALANCED,
    GROWTH;

    @Override
    public String toString() {
        return switch (this) {
            case CONSERVATIVE -> "Conservative";
            case BALANCED -> "Balanced";
            case GROWTH -> "Growth";
        };
    }
}

