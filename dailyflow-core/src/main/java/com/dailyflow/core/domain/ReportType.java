package com.dailyflow.core.domain;

public enum ReportType {
    DAILY("日报"),
    WEEKLY("周报");

    private final String label;

    ReportType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
