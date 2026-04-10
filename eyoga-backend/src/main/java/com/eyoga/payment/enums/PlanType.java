package com.eyoga.payment.enums;

public enum PlanType {
    WEEKLY,
    MONTHLY;

    public String toIciciFrequencyCode() {
        return switch (this) {
            case WEEKLY  -> "WK";
            case MONTHLY -> "MT";
        };
    }
}
