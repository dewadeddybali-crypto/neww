package com.odeclient.module;

public enum Category {
    HUD("HUD"),
    RENDER("Render"),
    MOVEMENT("Movement"),
    WORLD("World");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
