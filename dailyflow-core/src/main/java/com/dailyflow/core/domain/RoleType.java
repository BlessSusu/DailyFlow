package com.dailyflow.core.domain;

public enum RoleType {
    RD("研发"),
    PM("产品经理"),
    OPS("运营");

    private final String label;

    RoleType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
