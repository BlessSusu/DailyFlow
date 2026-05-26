package com.dailyflow.core.domain;

public enum StyleType {
    PROFESSIONAL("专业表述"),
    NEUTRAL("中性客观"),
    FACTUAL("简洁事实");

    private final String label;

    StyleType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
