package com.claudeclient.module;

public enum Category {
    HUD("HUD"),
    UTILITY("Utilitaires"),
    VISUAL("Visuel");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
