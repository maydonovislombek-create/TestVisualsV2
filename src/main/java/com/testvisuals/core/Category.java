package com.testvisuals.core;

public enum Category {
    HUD("HUD"),
    WORLD("World"),
    PLAYER("Player"),
    RENDER("Render");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
