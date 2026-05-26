package com.dailyflow.core.domain;

public enum ToneType {
    OBJECTIVE("严谨客观"),
    POSITIVE("积极主动"),
    BLOCKED("求助遇阻");

    private final String label;

    ToneType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
